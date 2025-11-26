package running_project.DAO;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import running_project.DTO.UserDTO;
import running_project.util.DBUtil;
import running_project.util.DateUtil;

public class UserDAO {

	private static final String SQL_INSERT = 
		     "BEGIN "
		    + "INSERT INTO user_tb ("
		    + "    USER_ID, USERNAME, EMAIL, PASSWORD, REGISTRATION_DATE, WEIGHT_KG, HEIGHT_CM" 
		    + ") VALUES("
		    + "    USER_SEQ.NEXTVAL, ?, ?, ?, ?, ?, ?" // 6개 ?와 NEXTVAL을 사용
		    + ") RETURNING user_id INTO ?; " // RETURNING INTO를 위한 OUT 파라미터
		    + "END;";
	
	// username으로 회원 검색
		private static final String SQL_SELECT_username = 
			"select * from user_tb where username = ?";
		
	// userID으로 회원 검색
		private static final String SQL_SELECT_ID = 
				"select * from user_tb where userID = ?";
		
	// 회원 정보 수정
	private static final String SQL_UPDATE = 
			"update user_tb set "
			+ "USERNAME=?, EMAIL=?, PASSWORD=? ,WEIGHT_KG=?, HEIGHT_CM=? "
			+ "where user_id = ?";
	// 회원 삭제
	private static final String SQL_DELETE = 
			"update user_tb set "
			+ "USERNAME='deleted_'||?, EMAIL=null, PASSWORD=null ,WEIGHT_KG=null, HEIGHT_CM=null, "
			+ "TOTAL_POINTS=0, IS_ACTIVE='N', WITHDRAWAL_DATE= sysdate "
			+ "where user_id = ?"; // 가입 날짜는 그대로 두기
	
	//--------------------------------------------------------------------------------
	
	// 회원 등록
	public String insert(UserDTO user) throws SQLException {
		Connection conn = null;
		CallableStatement st = null;
		ResultSet rs = null;
		String username = null;
		
		
		try {
			conn = DBUtil.dbConnect();
			st = conn.prepareCall(SQL_INSERT);
			//dto를 만들때는 일단 id에 null을 넣는다 
			st.setString(1, user.getUSERNAME());
			st.setString(2, user.getEMAIL());
			st.setString(3, user.getPASSWORD());
			st.setDate(4, DateUtil.convertSQLDate(user.getREGISTRATION_DATE()));
			st.setObject(5, user.getWEIGHT_KG());
			st.setObject(6, user.getHEIGHT_CM());
			//RETURNING 받을 변수 등록
	        st.registerOutParameter(7, java.sql.Types.INTEGER);
			
	        st.execute(); 
	        
	      //반환된 id 읽기
			int newId = st.getInt(7);
			user.setUSER_ID(newId);
			
	        username = user.getUSERNAME();


		} finally {
            DBUtil.dbDisConnect(conn, st, rs);
        }
		
		return username;
	}
	
	
	// username으로 회원 검색
	public UserDTO select(String username) {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		UserDTO user = null; 

		
		try {
			conn = DBUtil.dbConnect();
			st = conn.prepareStatement(SQL_SELECT_username);
			st.setString(1, username);
			rs = st.executeQuery();
			if (!rs.next()) {
				System.out.println("해당 username의 회원이 없습니다.");
				return null;
			}
	

			user = makeUser(rs); 
			
			
		} catch (SQLException e) {
			
			e.printStackTrace();
		} finally {
			DBUtil.dbDisConnect(conn, st, rs);
		}
		
		return user;
		
	}
	
	// username으로 회원 검색
		public UserDTO select(Integer userID) {
			Connection conn = null;
			PreparedStatement st = null;
			ResultSet rs = null;
			UserDTO user = null; 

			
			try {
				conn = DBUtil.dbConnect();
				st = conn.prepareStatement(SQL_SELECT_ID);
				st.setInt(1, userID);
				rs = st.executeQuery();
				if (!rs.next()) {
					System.out.println("해당 userID의 회원이 없습니다.");
					return null;
				}
		

				user = makeUser(rs); 
				
				
			} catch (SQLException e) {
				
				e.printStackTrace();
			} finally {
				DBUtil.dbDisConnect(conn, st, rs);
			}
			
			return user;
			
		}
	
	private UserDTO makeUser(ResultSet rs) throws SQLException {
		UserDTO user = new UserDTO();
		
		user.setUSER_ID(rs.getInt(1));
		user.setUSERNAME(rs.getString(2));
		user.setEMAIL(rs.getString(3));
		user.setPASSWORD(rs.getString(4));
		user.setREGISTRATION_DATE(rs.getDate(5));
		user.setWEIGHT_KG(rs.getInt(6));
		user.setHEIGHT_CM(rs.getInt(7));
		user.setTOTAL_POINTS(rs.getInt(8));
		user.setIS_ACTIVE(rs.getString(9).charAt(0));
		
		return user;
	}
	
	
	// 회원 정보 수정
	public String update(UserDTO user) throws SQLException {
		Connection conn = null;
		PreparedStatement st = null;
		ResultSet rs = null;
		String message = null;
	
		try {
			
			conn = DBUtil.dbConnect();
			st = conn.prepareStatement(SQL_UPDATE);
			st.setString(1, user.getUSERNAME());
			st.setString(2, user.getEMAIL());
			st.setString(3, user.getPASSWORD());
			st.setObject(4, user.getWEIGHT_KG());
			st.setObject(5, user.getHEIGHT_CM());
			st.setInt(6, user.getUSER_ID());
			
			message = st.executeUpdate() + "건 수정";
	
		}  finally {
			DBUtil.dbDisConnect(conn, st, rs);
		}
		return message;
	}
	

	// 회원 삭제
	public String delete(UserDTO user) {
		Connection conn = null;
	    PreparedStatement st = null;
		ResultSet rs = null;
		String message = null;
		Integer userId = user.getUSER_ID();
	
		try {
			conn = DBUtil.dbConnect();
			st = conn.prepareStatement(SQL_DELETE);
			st.setInt(1, userId);
			st.setInt(2, userId);
			int result = st.executeUpdate();
			message = result + "건 삭제";
			
		} catch (SQLException e) {
			message = e.getMessage();
			e.printStackTrace();
			
		} finally {
			DBUtil.dbDisConnect(conn, st, rs);
		}
		
		return message;
		
	}
	
	
	/*
	public static void main(String[] args) {
		
		UserDTO user = new UserDTO(null,"난지은", "jieun@naver.com", "ag67ag", new Date(), null, null);
		
		//UserDTO user1 = new UserDTO(1, "양지은", "jieun@naver.com", "ag67ag", new Date(), null, null);
		//UserView.display(user);
		insert(user);
		//select(1);
		//delete("난지은");
		//update(user1);
		
	}
	*/
	
}
