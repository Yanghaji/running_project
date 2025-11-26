package running_project.DAO;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import running_project.DTO.RunDTO;
import running_project.util.DBUtil;
import running_project.util.DateUtil;

public class RunDAO {
	/* 메서드 이름,역할
insertRunData(RunDataDTO run),새로운 달리기 기록을 DB에 삽입합니다.
selectRunList(int userId),해당 사용자의 모든 달리기 기록 목록을 조회합니다.
selectRunDetail(int runId),특정 달리기 기록의 상세 정보를 조회합니다.
	 * */
	
	private static final String SQL_INSERT = 
			 "BEGIN "
			 + "INSERT INTO rundata_tb VALUES("
			 + "    RUN_SEQ.NEXTVAL, ?, ?, ?, ?, ?, ?,?" 
			 + ") RETURNING run_id INTO ?; " // RETURNING INTO를 위한 OUT 파라미터
			 + "END;";
	
	
	
	private static final String SQL_SELECT_ALL = 
			"select * from rundata_tb where user_Id = ?";;
	
	
	
	// SQL_SELECT_BY_DATE (특정 날짜의 기록을 조회)
	// TRUNC(start_time)을 사용하면 시/분/초를 무시하고 날짜만 비교할 수 있습니다.
	private static final String SQL_SELECT_DATE = 
	        "SELECT *  "
	        + "FROM RUNDATA_TB "
	        + "WHERE user_id = ? "
	        + "  AND TRUNC(start_time) = ?";
			
	//-----------------------------------------------------------------------
	
	//selectRunDetail(Date startTime),특정 날짜의  달리기 기록의 상세 정보를 조회합니다.
	public  List<RunDTO> selectDATE(Integer userID, Date startDate) {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		List<RunDTO> runList = null;
		
		try {
			
			conn = DBUtil.dbConnect();
			st = conn.prepareStatement(SQL_SELECT_DATE);
			st.setInt(1, userID);
			st.setDate(2,  new java.sql.Date(startDate.getTime()));
			rs = st.executeQuery();
		
			
			runList = new ArrayList<>();
			while (rs.next()) {
	            RunDTO run = makeRun(rs);
	            runList.add(run);
	        }

	        
			
		} catch (SQLException e) {
			
			e.printStackTrace();
		} finally {
			DBUtil.dbDisConnect(conn, st, rs);
		}
		
		return runList;
		
	}
	
	
	//selectRunList(int userId),해당 사용자의 모든 달리기 기록 목록을 조회합니다.
	public List<RunDTO> selectAll(Integer userID) {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		List<RunDTO> runList = null;
		
		try {
			conn = DBUtil.dbConnect();
			st = conn.prepareStatement(SQL_SELECT_ALL);
			st.setInt(1, userID);
			rs = st.executeQuery();
			
			runList = new ArrayList<>();
			while (rs.next()) {
	            RunDTO run = makeRun(rs);
	            runList.add(run);
	        }
			
		} catch (SQLException e) {
			
			e.printStackTrace();
		} finally {
			DBUtil.dbDisConnect(conn, st, rs);
		}
		
		return runList;
		
	}

	private RunDTO makeRun(ResultSet rs) throws SQLException {
		RunDTO run = new RunDTO();
		run.setRUN_ID(rs.getInt(1));
		run.setUSER_ID(rs.getInt(2));
		// Date 대신 Timestamp로 가져와야 시간 정보 손실 없음
	    run.setSTART_TIME(rs.getTimestamp(3)); 
	    run.setEND_TIME(rs.getTimestamp(4));
		run.setDISTANCE_KM(rs.getDouble(5));
		run.setDURATION_SECONDS(rs.getInt(6));
		// CALORIES_BURNED는 NULLABLE이므로, Integer.valueOf() 또는 적절한 NULL 체크 필요
	    run.setCALORIES_BURNED(rs.getInt(7)); 
	    if (rs.wasNull()) { run.setCALORIES_BURNED(null); } // NULL 체크 추가
		run.setEARNED_POINTS(rs.getInt(8));
		
		return run;
	}

	

	
	// 기록하기
	public String insertRunData(RunDTO run) throws SQLException {
		Connection conn = null;
		CallableStatement st = null;
		ResultSet rs = null;
		String message = null;
		
		
		try {
			conn = DBUtil.dbConnect();
			st = conn.prepareCall(SQL_INSERT);
			
			st.setInt(1, run.getUSER_ID());
			st.setTimestamp(2, DateUtil.convertTimestamp(run.getSTART_TIME()));
			st.setTimestamp(3, DateUtil.convertTimestamp(run.getEND_TIME()));
			st.setDouble(4, run.getDISTANCE_KM());
			st.setInt(5, run.getDURATION_SECONDS());
			
			st.setInt(6, run.getCALORIES_BURNED());
			st.setInt(7, run.getEARNED_POINTS());
			
			//반환 받을 변수
			st.registerOutParameter(8,java.sql.Types.INTEGER);			
			
	        st.execute(); 
	        
	      //반환된 id 읽기
			int newId = st.getInt(8);
			run.setRUN_ID(newId);
			
			//message 
			message = "기록 입력 완료! ";


		} finally {
            DBUtil.dbDisConnect(conn, st, rs);
        }
		
		return message ;
	}
			
			
			
}
