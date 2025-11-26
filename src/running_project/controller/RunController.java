package running_project.controller;

import java.text.ParseException;
import java.util.Date;
import java.util.Scanner;

import running_project.DTO.RunDTO;
import running_project.DTO.UserDTO;
import running_project.common.ControllerInterface;
import running_project.service.RunService;
import running_project.service.UserService;
import running_project.util.DBUtil;
import running_project.util.DateUtil;
import running_project.view.RunView;
import running_project.view.UserView;

public class RunController implements ControllerInterface {
	RunService runService = new RunService(); 
	
	@Override
	public boolean execute(Scanner sc, UserDTO user) {
		boolean isStop = false;
		
		while(!isStop)
		{
			RunView.menu();
			int job = sc.nextInt();
			sc.nextLine(); //버퍼 비우기 

			
			switch (job) {
			case 1 -> {f_insert(sc,user);}
			case 2 -> {selectRunData(sc, user);}
			case 0 -> { isStop = true;}
			default -> {System.out.println("잘못된 메뉴 입력");}
			}

		} //while
		return false;// 정상적인 종료(0번 선택)는 false 반환
		
	}

	private void selectRunData(Scanner sc, UserDTO user) {
		boolean isStop = false;
		
		while(!isStop)
		{
			RunView.historyMenu();
			int job = sc.nextInt();
			sc.nextLine(); //버퍼 비우기 

			
			switch (job) {
			case 1 -> {f_selectAll(user);}
			case 2 -> {f_selectDate(sc, user);}
			case 0 -> { isStop = true;}
			default -> {System.out.println("잘못된 메뉴 입력");}
			}

		} //while
		
	}


	private void f_selectAll(UserDTO user) {
		RunView.print(runService.selectAll(user), user); 
		
	}

	private void f_selectDate(Scanner sc, UserDTO user) {
		boolean isValid = false;
	    
	    // 유효한 날짜를 입력할 때까지 반복
	    while (!isValid) {
	        System.out.print("조회하고 싶은 날짜를 입력하세요(yyyyMMdd)>>");
	        String startDateStr = sc.next();
	        sc.nextLine(); // 버퍼 비우기
	        
	        try {
	            // 1. Controller에서 DateUtil을 사용해 문자열을 util.Date로 변환 (유효성 검사)
	            Date startDate = DateUtil.stringToUtilDate(startDateStr); 
	            isValid = true; // 예외가 발생하지 않으면 유효성 통과
	            
	            // 2. Service 호출 (DAO로 전달하기 위해 util.Date 객체 전달)
	            // (Service는 이 util.Date를 받아 DAO로 넘기고, DAO 내부에서 sql.Date로 변환됨)
	            RunView.print(runService.selectDate(user, startDate), user);   

	        } catch (java.text.ParseException e) {
	            // 3. 예외 발생 시 사용자에게 재입력 유도
	            System.out.println("※※※ 오류: 날짜 형식이 올바르지 않습니다 (YYYYMMDD). 다시 입력하세요.※※※");
	            
	        } catch (Exception e) {
	            // Service나 다른 곳에서 발생할 수 있는 일반적인 예외 처리
	            System.out.println("※※※ 오류가 발생했습니다: " + e.getMessage()+"※※※");
	            break; // 치명적인 오류는 루프를 종료하고 상위 메뉴로 복귀
	        }
	    }
	  
	    
	}

	private void f_insert(Scanner sc, UserDTO user) {
	    boolean isValidInput = false;
	    Date startTime = null;
	    Date endTime = null;
	    double distance = 0;

	    while (!isValidInput) {
	        System.out.print("시작 시각 (yyyy-MM-dd HH:mm:ss) >> ");
	        String startStr = sc.nextLine();

	        System.out.print("종료 시각 (yyyy-MM-dd HH:mm:ss) >> ");
	        String endStr = sc.nextLine();

	        System.out.print("거리(km, 실수) >> ");
	        String distanceStr = sc.nextLine();

	        try {
	            // 거리 변환
	            distance = Double.parseDouble(distanceStr);
	            if (distance <= 0) {
	                System.out.println("※※※거리는 0보다 커야 합니다.※※※");
	                continue;
	            }

	            // 날짜 변환
	            startTime = DateUtil.stringToUtilDate(startStr, "yyyy-MM-dd HH:mm:ss");
	            endTime   = DateUtil.stringToUtilDate(endStr, "yyyy-MM-dd HH:mm:ss");

	            if (endTime.before(startTime)) {
	                System.out.println("※※※종료 시각은 시작 시각보다 빨라서는 안 됩니다.※※※");
	                continue;
	            }

	            isValidInput = true; // 모든 검증 통과

	        } catch (NumberFormatException e) {
	            System.out.println("※※※거리 입력이 잘못되었습니다. 숫자로 입력하세요.※※※");
	        } catch (java.text.ParseException e) {
	            System.out.println("※※※시각 형식이 올바르지 않습니다 (yyyy-MM-dd HH:mm:ss). 다시 입력하세요.※※※");
	        }
	    }

	    // RunDTO 생성 및 Service 호출
	    RunDTO run = new RunDTO(user.getUSER_ID(), startTime, endTime, distance);
	    String result = runService.insert(user, run);
	    System.out.println(result);
	}

}
		
	