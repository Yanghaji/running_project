package running_project.service;

import java.sql.SQLException;

import running_project.DAO.UserDAO;
import running_project.DTO.UserDTO;

public class UserService {
	
	private UserDAO userDAO = new UserDAO();

	public String delete(UserDTO user) {
		return userDAO.delete(user);
	}

	public UserDTO select(String username) {
		return userDAO.select(username);
	}

	public String update(UserDTO user) {
		try {
			return "<수정 성공!>" + userDAO.update(user);
			
		} catch (SQLException e) {
			 String msg = e.getMessage();
			 
			 // 중복 username/email 처리
	         if(msg.contains("unique constraint") || msg.contains("ORA-00001")) {
	                return "※※※이미 존재하는 이름 또는 이메일입니다.※※※";
	         }
	         // 타입 오류 처리
	         if(msg.contains("invalid number") || msg.contains("ORA-01722")) {
	                return "※※※입력 값의 타입이 잘못되었습니다.※※※";
	         }

	         // 기타 DB 오류
	         return "※※※회원 정보 수정 실패!: " + msg+"※※※";
		}
		
	}

	public String insert(UserDTO user) {
		
		try {
			String username =  userDAO.insert(user);
			return "회원가입 성공! 새 username: " + username;

		} catch (SQLException e) {
			 String msg = e.getMessage();
			 
			 // 중복 username/email 처리
	            if(msg.contains("unique constraint") || msg.contains("ORA-00001")) {
	                return "※※※이미 존재하는 이름 또는 이메일입니다.※※※";
	            }
	            // 타입 오류 처리
	            if(msg.contains("invalid number") || msg.contains("ORA-01722")) {
	                return "※※※입력 값의 타입이 잘못되었습니다.※※※";
	            }

	            // 기타 DB 오류
	            return "※※※회원가입 실패: " + msg+"※※※";
		}
	}
	
}
