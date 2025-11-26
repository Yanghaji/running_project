package running_project.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import running_project.DAO.PointDAO;
import running_project.DAO.ProductDAO;
import running_project.DTO.PointDTO;
import running_project.DTO.ProductDTO;
import running_project.DTO.UserDTO;
import running_project.util.DBUtil;

//이따가 포인트 감소도....

public class PointService {
    private final PointDAO pointDAO = new PointDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private static final int DAILY_LIMIT = 200; // 하루 최대 적립 한도
    
  //------------------------------------------------------
    //오늘 얻은 포인트 조회
    public Integer selectDailyEarnedPoints(Integer user_ID) {
		// TODO Auto-generated method stub
		return pointDAO.selectDailyEarnedPoints(user_ID);
	}
  //------------------------------------------------------
    // 포인트 사용
    /**
     * 상품 구매 시 포인트 차감 및 재고 감소 트랜잭션을 처리합니다.
     * @param user 현재 로그인된 UserDTO (잔액 업데이트용)
     * @param product 구매할 ProductDTO (가격, ID 정보 포함)
     * @throws SQLException 트랜잭션 오류 발생 시
     */
    public void usePointsTransaction(UserDTO user, ProductDTO product) throws SQLException {
        Connection conn = null;
        int pointsCost = product.getPOINT_COST();
        
        try {
            conn = DBUtil.dbConnect();
            conn.setAutoCommit(false); // ★ 트랜잭션 시작

            // 1. 현재 총 포인트 조회 (DB에서 최신 값 가져오기)
            int currentTotalPoints = pointDAO.selectUserTotalPoints(user.getUSER_ID());
            int newTotalPoints = currentTotalPoints - pointsCost; // 차감된 새 잔액

            // 2. POINT_TB에 기록할 DTO 생성 (사용이므로 POINTS_CHANGE는 음수)
            PointDTO point = PointDTO.builder()
                    .USER_ID(user.getUSER_ID())
                    .TRANSACTION_TYPE("PURCHASE")
                    .POINTS_CHANGE(-pointsCost) // 사용은 음수(-)
                    .TRANSACTION_DATE(new Date()) 
                    .RELATED_PRODUCT_ID(product.getPRODUCT_ID()) // 구매한 상품 ID 기록
                    .CUMULATIVE_POINTS(newTotalPoints)
                    .build();

            // 3. DAO 호출 1: POINT_TB 삽입 및 USER_TB 잔액 업데이트
            pointDAO.insertTransactionAndUpdateUser(conn, point, newTotalPoints);
            
            // 4. DAO 호출 2: PRODUCT_TB 재고 감소 (-1)
            productDAO.updateStock(conn, product.getPRODUCT_ID(), -1); 

            // 5. 모든 DB 작업 성공 시, DTO 및 DB 반영
            user.setTOTAL_POINTS(newTotalPoints); // 애플리케이션 DTO 업데이트
            conn.commit(); // ★ 트랜잭션 커밋
            
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback(); // ★ 오류 발생 시 롤백 (POINT_TB 기록, USER_TB 잔액, PRODUCT_TB 재고 모두 원상 복귀)
            }
            throw e; // Controller로 예외 전파
        } finally {
            DBUtil.dbDisConnect(conn, null, null);
        }
    
    }
  //------------------------------------------------------
    
    /**
     * 특정 사용자의 포인트 거래 내역 목록을 DAO로부터 가져옵니다.
     * 이 메서드는 Controller에서 직접 호출됩니다.
     */
    public List<PointDTO> selectPointHistory(int userId) {
        // DAO에서 RuntimeException을 던지도록 구현했으므로, Service는 간단히 호출만 합니다.
        return pointDAO.selectPointHistory(userId);
    }
    
    //------------------------------------------------------
    
    /**
     * 달리기 기록 시 포인트를 적립하고, POINT_TB와 USER_TB를 모두 업데이트하는 트랜잭션을 처리합니다.
     * @param user 현재 로그인된 UserDTO (DB 업데이트 후 이 DTO도 업데이트됩니다.)
     * @param runId 관련 Run ID
     * @param calculatedPoints 거리 기반으로 계산된 기본 획득 포인트
     * @return 최종 적립된 포인트 (0일 수도 있음)
     * @throws SQLException 트랜잭션 중 오류 발생 시
     */
    public int earnPointsTransaction(UserDTO user, int runId, int calculatedPoints) throws SQLException {
        Connection conn = null;
        int finalEarnedPoints = 0;
        
        try {
            conn = DBUtil.dbConnect();
            conn.setAutoCommit(false); // ★ 트랜잭션 시작

            // 1. 일일 한도 체크 및 최종 적립 포인트 계산
            int earnedToday = pointDAO.selectDailyEarnedPoints(user.getUSER_ID());
            int remainingLimit = DAILY_LIMIT - earnedToday;

            if (remainingLimit <= 0) {
                finalEarnedPoints = 0;
            } else {
                // 남은 한도와 계산된 기본 포인트 중 더 작은 값을 최종 적립 포인트로 확정
                finalEarnedPoints = Math.min(calculatedPoints, remainingLimit);
            }
            
            // 2. 최종 적립 포인트가 0보다 클 경우에만 DB 작업 수행
            if (finalEarnedPoints > 0) {
                // 3. 현재 총 포인트 조회 (DB에서 최신 값 가져오기)
                int currentTotalPoints = pointDAO.selectUserTotalPoints(user.getUSER_ID());
                int newTotalPoints = currentTotalPoints + finalEarnedPoints;
                
                // 4. POINT_TB에 기록할 DTO 생성
                PointDTO point = PointDTO.builder()
                        .USER_ID(user.getUSER_ID())
                        .TRANSACTION_TYPE("EARN")
                        .POINTS_CHANGE(finalEarnedPoints)
                        .RELATED_RUN_ID(runId)
                        .CUMULATIVE_POINTS(newTotalPoints)
                        .build();

                // 5. POINT_TB 삽입 및 USER_TB 업데이트 (DAO 메서드 호출)
                pointDAO.insertTransactionAndUpdateUser(conn, point, newTotalPoints);
                
                // 6. 애플리케이션 DTO 업데이트
                user.setTOTAL_POINTS(newTotalPoints); // 유저 업데이트 
            }
            
            conn.commit(); // ★ 트랜잭션 커밋
            return finalEarnedPoints;
            
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback(); // ★ 오류 발생 시 롤백
            }
            throw e;
        } finally {
            DBUtil.dbDisConnect(conn, null, null); // Connection 닫기
        }
    }
	

	
}