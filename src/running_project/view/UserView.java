package running_project.view;

import running_project.DTO.UserDTO;

public class UserView {
	public static void menu() {
		System.out.println("==========회원 정보 메뉴==========");
		System.out.println("1. 회원 정보 조회 | 2. 회원 정보 수정 ");
		System.out.println("3. 회원 탈퇴     | 0. 이전 메뉴");
		System.out.println("==============================");
		System.out.print("작업선택>>");
	}
	
	
	public static void print(String message) {
		System.out.println("[알림]" + message);
	}

	public static void print(UserDTO user) {
		display(user);
	}
	
	public static void display(UserDTO user) {
		if(user==null) {
			System.out.println("회원이 존재하지않습니다.");
			return;
		}
		System.out.println("회원 아이디:" + user.getUSER_ID());
		System.out.println("회원 이름:" + user.getUSERNAME());
		System.out.println("회원 이메일:" + user.getEMAIL());
		System.out.println("회원 비밀번호:" + user.getPASSWORD());
		System.out.println("회원 가입 날짜:" + user.getREGISTRATION_DATE());
		System.out.println("회원 몸무게:" + user.getWEIGHT_KG());
		System.out.println("회원 키:" + user.getHEIGHT_CM());
		System.out.println("회원 포인트:" + user.getTOTAL_POINTS());
		System.out.println("회원 활동여부:" + user.getIS_ACTIVE());
		System.out.println("회원 탈퇴 날짜:" + user.getWithdrawal_date());
		
		System.out.println("-----------------------------");
	}
}
