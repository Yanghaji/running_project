package running_project.service;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import running_project.DAO.RunDAO;
import running_project.DTO.RunDTO;
import running_project.DTO.UserDTO;

public class RunService {
	private RunDAO runDAO = new RunDAO();
	private PointService pointService = new PointService();
		
	
	public String insert(UserDTO user, RunDTO run) {
	    long diffMs = run.getEND_TIME().getTime() - run.getSTART_TIME().getTime();
	    Integer duration = (int) (diffMs / 1000); // 지속시간 (초 단위)

	    // 칼로리 계산 (몸무게가 없으면 null)
	    Integer kcal = null;
	    Integer weightKg = user.getWEIGHT_KG();
	    if (weightKg != null) { // 몸무게가 있으면 계산
	        double distanceKm = run.getDISTANCE_KM();
	        double durationHours = duration / 3600.0;
	        double speedKmh = distanceKm / durationHours;        // km/h
	        double speedMMin = speedKmh * 1000 / 60.0;           // m/min
	        double vo2 = 0.2 * speedMMin + 3.5;                 // ACSM VO2 공식
	        double met = vo2 / 3.5;                             // MET
	        double cal = met * weightKg * durationHours;        // 칼로리
	        kcal = (int) Math.round(cal);
	    }

	    //포인트 계산
	    
		final int DAILY_LIMIT = 200; // 일일 적립 한도
		final int POINTS_PER_KM = 50; // km당 50원
		
		// 1. (PointService를 통해) 오늘 이미 적립한 포인트를 가져옵니다.
		Integer earnedToday = pointService.selectDailyEarnedPoints(user.getUSER_ID()); // 예: 150점
		int remainingLimit = DAILY_LIMIT - earnedToday; // 남은 한도: 200 - 150 = 50점
		
		// 2. 런닝 거리 기반으로 계산된 기본 획득 포인트 (예: 10km * 50 = 500점)
		int baseEarnedPoints = (int) (run.getDISTANCE_KM() * POINTS_PER_KM); // 예: 500점
		
		// 3. 최종 획득 포인트 확정 (작은 값 선택)
		int finalEarnedPoints;
		if (baseEarnedPoints > remainingLimit) {
		    // 기본 포인트(500)가 남은 한도(50)보다 크면, 남은 한도만 부여
		    finalEarnedPoints = remainingLimit; 
		} else {
		    // 기본 포인트(50)가 남은 한도(500)보다 작으면, 기본 포인트 부여
		    finalEarnedPoints = baseEarnedPoints;
		}
		
	
	    // DTO에 세팅
	    run.setDURATION_SECONDS(duration);
	    run.setCALORIES_BURNED(kcal); // 몸무게 없으면 null 그대로
	    run.setEARNED_POINTS(finalEarnedPoints);

	    try {
	        runDAO.insertRunData(run);
	        
	     // 3-2. PointService에 트랜잭션 위임 (포인트 적립, POINT_TB 기록, USER_TB 업데이트)
	        int finalPoints = pointService.earnPointsTransaction(
	            user, 
	            run.getRUN_ID(), // RunDAO에서 받은 ID
	            run.getEARNED_POINTS() // Base Points
	        );

	        return "달리기 기록 완료! (최종 획득 포인트: " + finalPoints + "점)";
	        
	    } catch (SQLException e) {
	        String msg = e.getMessage();
	        return "※※※달리기 기록 실패: " + msg + "※※※";
	    }
	}

	
	public List<RunDTO> selectDate(UserDTO user, Date startDate){
		Integer userID = user.getUSER_ID();
		List<RunDTO> runList = runDAO.selectDATE(userID, startDate);
		if (runList.isEmpty()) {
            System.out.println("!해당 날짜의 달리기 기록이 없습니다.");
            return null;
        } 
		return runList;
	}
	
	
	public List<RunDTO> selectAll(UserDTO user){
		Integer userID = user.getUSER_ID();
		List<RunDTO> runList = runDAO.selectAll(userID);
		// 조회 결과 없음
        if (runList.isEmpty()) {
            System.out.println("!해당 userID의 달리기 기록이 없습니다.");
            return null;
        }
        
        return runList;
	}
	
	
}
