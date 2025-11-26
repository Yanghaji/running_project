package running_project.view;

import java.util.List;

import running_project.DTO.RunDTO;
import running_project.DTO.UserDTO;

public class RunView {
    public static void menu() {
        System.out.println("==========달리기 메뉴==========");
        System.out.println("1. 새로운 달리기 기록하기");
        System.out.println("2. 달리기 기록 조회 | 0. 이전 메뉴");
        System.out.println("============================");
        System.out.print("작업선택>>");
    }
 // 서브 메뉴 추가
    public static void historyMenu() {
        System.out.println("========달리기 기록 조회========");
        System.out.println("1. 전체 기록 목록 조회");
        System.out.println("2. 특정 날짜 기록 조회");
        System.out.println("0. 이전 메뉴");
        System.out.println("============================");
        System.out.print("작업선택>>");
    
}
	
	public static void print(String message) {
		System.out.println("[알림]" + message);
	}

	public static void print(RunDTO run, UserDTO user) {
		display(run, user);
	}
	
	public static void print(List<RunDTO> runList,  UserDTO user) {
		print("------run 기록 List------");
		for(RunDTO run:runList) {
			display(run,user);
		}
	}
	
	public static void display(RunDTO run , UserDTO user) {
		if(run==null) {
			System.out.println("달리기 기록이 존재하지않습니다.");
			return;
		}
		
		System.out.println("달리기 아이디:" + run.getRUN_ID());
		System.out.println("회원 이름:" + user.getUSERNAME());
		System.out.println("시작 시간:" + run.getSTART_TIME());
		System.out.println("거리:" + run.getDISTANCE_KM());
		System.out.println("지속 시간:" + run.getDURATION_SECONDS());
		System.out.println("소모된 칼로리:" + run.getCALORIES_BURNED());
		System.out.println("얻은 포인트:" + run.getEARNED_POINTS());
		
		System.out.println("-----------------------------");
	}
	
	
	
	
	
}
