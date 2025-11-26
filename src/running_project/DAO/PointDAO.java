package running_project.DAO;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import running_project.DTO.PointDTO;
import running_project.util.DBUtil;
import running_project.util.DateUtil;

public class PointDAO {
	
	// 새로운 포인트 거래 기록 삽입 (Callable Statement)
    private static final String SQL_INSERT = 
             "BEGIN "
             + "INSERT INTO POINT_TB ("
             + "    TRANSACTION_ID, USER_ID, TRANSACTION_TYPE, POINTS_CHANGE, TRANSACTION_DATE, RELATED_RUN_ID, RELATED_PRODUCT_ID, CUMULATIVE_POINTS"
             + ") VALUES ("
             + "    POINT_SEQ.NEXTVAL, ?, ?, ?, SYSDATE, ?, ?, ? " 
             + ") RETURNING transaction_id INTO ?; " // 7개의 ? 와 1개의 OUT 파라미터
             + "END;";
    
    // 오늘 00시 이후 해당 사용자가 적립한 포인트 합계 조회 (일일 한도 체크용)
    private static final String SQL_SELECT_DAILY_EARNED_POINTS = 
            "SELECT NVL(SUM(POINTS_CHANGE), 0) FROM POINT_TB "
            + "WHERE USER_ID = ? AND TRANSACTION_TYPE = 'EARN' "
            + "AND TRANSACTION_DATE >= TRUNC(SYSDATE)"; // SYSDATE의 시간을 무시하고 날짜만 비교 오늘 자정 이후에 발생한 모든 기록

    // USER_TB에서 현재 누적 포인트 조회
    private static final String SQL_SELECT_TOTAL_POINTS =
            "SELECT TOTAL_POINTS FROM USER_TB WHERE USER_ID = ?";
            
    // USER_TB의 TOTAL_POINTS 업데이트
    private static final String SQL_UPDATE_TOTAL_POINTS = 
            "UPDATE USER_TB SET TOTAL_POINTS = ? WHERE USER_ID = ?";

   // 거래내역조회
    private static final String SQL_SELECT_HISTORY = 
        "SELECT TRANSACTION_ID, USER_ID, TRANSACTION_TYPE, POINTS_CHANGE, TRANSACTION_DATE, "
        + "RELATED_RUN_ID, RELATED_PRODUCT_ID, CUMULATIVE_POINTS "
        + "FROM POINT_TB "
        + "WHERE USER_ID = ? "
        + "ORDER BY TRANSACTION_DATE DESC"; // 최신 거래가 위로 오도록 정렬
    // -----------------------------------------------------------------------
    /**
     * 특정 사용자의 모든 포인트 거래 내역을 조회합니다.
     */
    public List<PointDTO> selectPointHistory(int userId) {
        Connection conn = null;
        PreparedStatement st = null;
        ResultSet rs = null;
        List<PointDTO> historyList = new ArrayList<>();
        
        try {
            conn = DBUtil.dbConnect();
            st = conn.prepareStatement(SQL_SELECT_HISTORY);
            st.setInt(1, userId);
            rs = st.executeQuery();
            
            while (rs.next()) {
                PointDTO point = makePointDTO(rs); 
                historyList.add(point);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("포인트 내역 조회 중 DB 오류 발생", e);
        } finally {
            DBUtil.dbDisConnect(conn, st, rs);
        }
        return historyList;
    }
    
    
    private PointDTO makePointDTO(ResultSet rs) throws SQLException {
		PointDTO point = new PointDTO();
		
		point.setTRANSACTION_ID(rs.getInt(1));
		point.setUSER_ID(rs.getInt(2));
		point.setTRANSACTION_TYPE(rs.getString(3));
		point.setPOINTS_CHANGE(rs.getInt(4));
		point.setTRANSACTION_DATE(rs.getDate(5));
		point.setRELATED_RUN_ID(rs.getInt(6));
		point.setRELATED_PRODUCT_ID(rs.getInt(7));
		point.setCUMULATIVE_POINTS(rs.getInt(8));
    	
    	
		return point;
	}

	//오늘 해당 사용자가 적립한 포인트의 합계를 조회합니다.
    public int selectDailyEarnedPoints(int userId) {
        Connection conn = null;
        PreparedStatement st = null;
        ResultSet rs = null;
        int totalEarned = 0;
        
        try {
            conn = DBUtil.dbConnect();
            st = conn.prepareStatement(SQL_SELECT_DAILY_EARNED_POINTS);
            st.setInt(1, userId);
            rs = st.executeQuery();
            
            if (rs.next()) {
                totalEarned = rs.getInt(1); 
            }
        } catch (SQLException e) {
            e.printStackTrace();
            // 치명적인 오류 발생 시 RuntimeException을 던져 Service에서 롤백 가능하도록 처리
            throw new RuntimeException("일일 적립 포인트 조회 중 오류 발생", e); 
        } finally {
            DBUtil.dbDisConnect(conn, st, rs);
        }
        return totalEarned;
    }

    /**
     * 현재 USER_TB에 저장된 누적 포인트를 조회합니다. (트랜잭션 시작 전 값 확인용)
     */
    public int selectUserTotalPoints(int userId) throws SQLException {
        Connection conn = null;
        PreparedStatement st = null;
        ResultSet rs = null;
        int totalPoints = 0;
        
        try {
            conn = DBUtil.dbConnect();
            st = conn.prepareStatement(SQL_SELECT_TOTAL_POINTS);
            st.setInt(1, userId);
            rs = st.executeQuery();
            
            if (rs.next()) {
                totalPoints = rs.getInt(1);
            }
        } finally {
            DBUtil.dbDisConnect(conn, st, rs);
        }
        return totalPoints;
    }
    
    /**
     * 포인트 거래 기록을 POINT_TB에 삽입하고, USER_TB의 TOTAL_POINTS를 업데이트합니다.
     * Service에서 트랜잭션 관리를 위해 Connection을 받습니다.
     */
    public void insertTransactionAndUpdateUser(Connection conn, PointDTO point, int newTotalPoints) throws SQLException {
        CallableStatement cs = null;
        PreparedStatement ps = null;

        // 1. POINT_TB에 기록 삽입
        try {
            cs = conn.prepareCall(SQL_INSERT);
            
            cs.setInt(1, point.getUSER_ID());
            cs.setString(2, point.getTRANSACTION_TYPE());
            cs.setInt(3, point.getPOINTS_CHANGE());
            
            // RELATED_RUN_ID (NULL 처리)
            if (point.getRELATED_RUN_ID() != null) {
                cs.setInt(4, point.getRELATED_RUN_ID());
            } else {
                cs.setNull(4, java.sql.Types.INTEGER);
            }
            // RELATED_PRODUCT_ID (NULL 처리)
            if (point.getRELATED_PRODUCT_ID() != null) {
                cs.setInt(5, point.getRELATED_PRODUCT_ID());
            } else {
                cs.setNull(5, java.sql.Types.INTEGER);
            }
            
            cs.setInt(6, point.getCUMULATIVE_POINTS());
            cs.registerOutParameter(7, java.sql.Types.INTEGER); // OUT 파라미터
            
            cs.execute();
            point.setTRANSACTION_ID(cs.getInt(7));

        } finally {
            DBUtil.dbDisConnect(null, cs, null); 
        }
        
        // 2. USER_TB의 TOTAL_POINTS 업데이트
        try {
            ps = conn.prepareStatement(SQL_UPDATE_TOTAL_POINTS);
            ps.setInt(1, newTotalPoints);
            ps.setInt(2, point.getUSER_ID());
            ps.executeUpdate();
        } finally {
            DBUtil.dbDisConnect(null, ps, null); 
        }
    }
}


