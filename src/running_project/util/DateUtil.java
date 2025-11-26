package running_project.util;

import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DateUtil {
	
	public static java.sql.Date convertSQLDate(Date dt) {
		java.sql.Date dt2 = new java.sql.Date(dt.getTime());
		return dt2;
		
	}
	
	public static java.sql.Date convertSQLDate(String dateStr) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		Date dt2 = null;
		java.sql.Date dt3  = null;
		//Exception : 1)unchecked 2)checked: 컴파일시 반드시 처리
		try {
			dt2 = sdf.parse(dateStr);
			dt3 = new java.sql.Date(dt2.getTime());
			
			
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return dt3;
	}
	
	public static Timestamp convertTimestamp(Date date) {
	    if (date == null) return null;
	    return new Timestamp(date.getTime());
	}

	
	public static Timestamp convertTimestamp(String dateStr) {
	    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	    try {
	        Date dt = sdf.parse(dateStr);
	        return new Timestamp(dt.getTime());
	    } catch (ParseException e) {
	        e.printStackTrace();
	        return null;
	    }
	}
	
	/** 문자열(YYYYMMDD)을 java.util.Date 객체로 변환 */
	// selectDate를 위한 것
    public static Date stringToUtilDate(String dateStr) throws ParseException {
        // "20251124" 형태를 파싱하기 위한 포맷
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd");
        
        // 엄격한 형식 체크를 위해 설정 (2025/11/24 같은 잘못된 형식을 막음)
        formatter.setLenient(false); 
        
        return formatter.parse(dateStr); // ParseException 발생 가능
    }
    //insert를 위한 것  
    public static Date stringToUtilDate(String dateStr, String format) throws ParseException {
        SimpleDateFormat formatter = new SimpleDateFormat(format);
        formatter.setLenient(false); 
        return formatter.parse(dateStr);
    }
	

}

