package running_project.controller;

import java.util.Date;
import java.util.Scanner;

import running_project.DTO.UserDTO;
import running_project.service.UserService;

public class FrontController {
	// 로그인 상태와 현재 사용자 정보를 관리할 변수 (실제 앱에서는 세션/DB로 관리)
    private static Integer logInUser = null;
	
	
	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		boolean isStop = false;
		while(!isStop)
		{
			System.out.println("==========시작 메뉴==========");
			System.out.println("1. 회원 가입(필수:이름,이메일,비번)");
			System.out.println("2. 로그인     | 0. 종료      ");
			System.out.println("===========================");
			System.out.print("작업선택>>");
			int job = sc.nextInt();
			sc.nextLine(); //버퍼 비우기 
			
			switch (job) {
			case 1 -> {f_register(sc);}
			case 2 -> {f_login(sc);}
			case 0 -> { isStop = true;}
			default -> {System.out.println("잘못된 메뉴 입력");}
			}
			
			
			
		} //while
		
		
		
	}//main
	
	private static void f_login(Scanner sc) {
	    System.out.print("유저 이름 >> ");
	    String username = sc.nextLine();

	    System.out.print("비밀번호 >> ");
	    String password = sc.nextLine();

	    UserService userService = new UserService();
	    UserDTO user = userService.select(username);

	    
	    if(user == null) {
	        System.out.println("존재하지 않는 유저 이름입니다.");
	        return;
	    }

	    if(!user.getPASSWORD().equals(password)) {
	        System.out.println("비밀번호가 일치하지 않습니다.");
	        return;
	    }

	    // 로그인 성공
	    logInUser = user.getUSER_ID();
	    System.out.println(user.getUSERNAME() + "님, 로그인 성공!");
	    
	    // 로그인 후 메뉴 이동
	    postLoginMenu(sc, user);
	}


	private static void postLoginMenu(Scanner sc, UserDTO user) {
		while(user != null) {
			System.out.println("===========로그인 메뉴===========");
			System.out.println("1. 회원 정보    | 2. 달리기  ");
			System.out.println("3. 구매와 포인트 | 4. 로그아웃");
			System.out.println("==============================");
			System.out.print("작업선택>>");
			int job = sc.nextInt();
			sc.nextLine(); //버퍼 비우기 
			boolean needsLogout = false;
			
			switch(job) {
			case 1 -> {
				UserController uc = new UserController();
				// UserController의 반환 값(탈퇴 여부)을 받습니다.
                boolean isUserDeleted = uc.execute(sc, user);
                if (isUserDeleted) {  
                    needsLogout = true; // 탈퇴했으므로 로그아웃 처리
                }
			}
			case 2 -> {
				RunController rc = new RunController();
				rc.execute(sc, user);
			}
			case 3 -> {PointController rc = new PointController();
						rc.execute(sc, user);}
			case 4 -> {needsLogout = true;} // 로그아웃 요청
			default -> {System.out.println("잘못된 메뉴 입력");}
			
			}
			if (needsLogout) {
				logInUser = null;
	            user = null;      // 현재 루프 종료
	            System.out.println(">> 시작 메뉴로 돌아갑니다.");
	        }
		}
		
	}

	private static void f_register(Scanner sc) {
	    System.out.println("----------회원 가입----------");

	    System.out.print("유저 이름>> ");
	    String username = sc.nextLine();
	    if(username == null || username.isEmpty()) {
            System.out.println("※※※회원 이름을 입력해주세요.※※※");
            return;
        }

	    System.out.print("이메일>> ");
	    String email = sc.nextLine();
	    if(email == null || email.isEmpty()) {
	    	System.out.println("※※※이메일을 입력해주세요.※※※");
            return;
        }

	    System.out.print("비밀번호>> ");
	    String password = sc.nextLine();
	    if(password == null || password.isEmpty()) {
	    	System.out.println("※※※비밀번호를 입력해주세요.※※※");
            return;
        }

	    System.out.print("몸무게(선택, 없으면 Enter)>> ");
	    String wtStr = sc.nextLine();
	    Integer weight = wtStr.isEmpty() ? null : Integer.parseInt(wtStr);

	    System.out.print("키(선택, 없으면 Enter)>> ");
	    String htStr = sc.nextLine();
	    Integer height = htStr.isEmpty() ? null : Integer.parseInt(htStr);

	    UserDTO user = new UserDTO(
	        username, email, password, new Date(), weight, height
	    );

	    UserService userService = new UserService();
	    String result = userService.insert(user);
	    System.out.println(result);
	}

	
	
	
	
}//class
