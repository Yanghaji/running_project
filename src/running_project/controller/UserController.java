package running_project.controller;

import java.util.Scanner;

import running_project.DTO.UserDTO;
import running_project.common.ControllerInterface;
import running_project.service.UserService;
import running_project.view.UserView;

public class UserController implements ControllerInterface {
	UserService userService = new UserService(); 
	
	@Override
	public boolean execute(Scanner sc, UserDTO user) {
		boolean isStop = false;
		
		while(!isStop)
		{
			UserView.menu();
			int job = sc.nextInt();
			sc.nextLine(); //버퍼 비우기 

			
			switch (job) {
			case 1 -> {f_select(user);}
			case 2 -> {f_update(sc,user);}
			case 3 -> {
				f_delete(user); 
				// 삭제 성공 시, 즉시 true를 반환하여 상위 메뉴에 종료를 알립니다.
                return true; // <--- ★ 여기가 핵심: 탈퇴 성공을 알림
			}
			case 0 -> { isStop = true;}
			default -> {System.out.println("잘못된 메뉴 입력");}
			}

		} //while
		return false;// 정상적인 종료(0번 선택)는 false 반환
		
	}

	private void f_delete(UserDTO user) {
		UserView.print(userService.delete(user));

	}

	private void f_update(Scanner sc, UserDTO user) {
		System.out.println("<수정 전>");
		UserView.print(user); 
	    // 원래 값 백업
		Integer oldId = user.getUSER_ID();
	    String oldName = user.getUSERNAME();
	    String oldEmail = user.getEMAIL();
	    String oldPwd = user.getPASSWORD();
	    Integer oldWt = user.getWEIGHT_KG();
	    Integer oldHt = user.getHEIGHT_CM();
		
		System.out.print("이름(" + oldName + ") >> ");
	    String newName = sc.nextLine();
	    if (newName.isEmpty()) newName = oldName;

	    System.out.print("이메일(" +oldEmail + ") >> ");
	    String newEmail = sc.nextLine();
	    if (newEmail.isEmpty()) newEmail = oldEmail;

	    System.out.print("비밀번호(" + oldPwd + ") >> ");
	    String newPwd = sc.nextLine();
	    if (newPwd.isEmpty()) newPwd = oldPwd;
	    
	    System.out.print("몸무게(" + oldWt + ") >> ");
	    String newWtStr = sc.nextLine();
	    Integer newWt;
	    if (newWtStr.isEmpty()) {
	        newWt = oldWt;
	    } else {
	        newWt = Integer.parseInt(newWtStr);
	    }

	    System.out.print("키(" + oldHt + ") >> ");
	    String newHtStr = sc.nextLine();
	    Integer newHt;
	    if (newHtStr.isEmpty()) {
	        newHt = oldHt;
	    } else {
	        newHt = Integer.parseInt(newHtStr);
	    }

	    // DTO에 먼저 적용 ❌
	    // DB 성공 후에만 적용해야 함

	    // 임시 DTO로 업데이트 요청
	    UserDTO temp = new UserDTO(newName,newEmail,newPwd,newWt,newHt);
	    temp.setUSER_ID(oldId);
	    String result = userService.update(temp);
	    UserView.print(result);
	    
	    // 성공 여부 판단
	    if (!result.contains("성공")) {
	        UserView.print("DB 업데이트 실패 → 기존 정보 유지됩니다.");
	        return;
	    }

	    // ★ 성공하면 진짜 user 업데이트
	    user.setUSERNAME(newName);
	    user.setEMAIL(newEmail);
	    user.setPASSWORD(newPwd);
	    user.setWEIGHT_KG(newWt);
	    user.setHEIGHT_CM(newHt);
		
		
	}

	private void f_select(UserDTO user) {
		UserView.print(user);
		
	}


}
