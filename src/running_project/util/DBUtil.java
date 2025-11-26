package running_project.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DBUtil {

	public static Connection dbConnect() {
		Connection conn =null;
		
		Properties pro = new Properties();
		String path = "oracleDB.properties";

		InputStream is =DBUtil.class.getResourceAsStream(path);
		
		try {
			pro.load(is);
			String driver = pro.getProperty("driver");
			String url = pro.getProperty("url");
			String id = pro.getProperty("username");
			String pass = pro.getProperty("password");
				
			Class.forName(driver);
		
			conn = DriverManager.getConnection(url,id,pass);
			//System.out.println(conn);
			
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
			
		} catch (IOException e) {
			e.printStackTrace();
			
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return conn;
	}


	public static void dbDisConnect(Connection conn, Statement st, ResultSet rs) {
		try {
			if (rs!=null) rs.close();
			if (st!=null) st.close();
			if (conn!=null) conn.close();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}
}
