package running_project.DTO;

import java.io.Reader;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import lombok.ToString;

@AllArgsConstructor
@ToString
@Getter @Setter
public class UserDTO {
	@NonNull private Integer USER_ID;
	private String USERNAME;
	private String EMAIL;
	private String PASSWORD;
	@NonNull private Date REGISTRATION_DATE;
	private Integer WEIGHT_KG;
	private Integer HEIGHT_CM;
	@NonNull private Integer TOTAL_POINTS;
	@NonNull private char IS_ACTIVE;
	private Date withdrawal_date;
	
	//조회전용 -> all
	
	
	//회원가입 
	public UserDTO( String USERNAME, String EMAIL,
            String PASSWORD, Date REGISTRATION_DATE,
            Integer WEIGHT_KG, Integer HEIGHT_CM) {

			 this.USERNAME = USERNAME;
			 this.EMAIL = EMAIL;
			 this.PASSWORD = PASSWORD;
			 this.REGISTRATION_DATE = REGISTRATION_DATE;
			 this.WEIGHT_KG = WEIGHT_KG;
			 this.HEIGHT_CM = HEIGHT_CM;
			 // 기본값
			 this.IS_ACTIVE = 'Y';
			 this.TOTAL_POINTS = 0; 
			 
	}
	
	// 수정 전용
	public UserDTO( String USERNAME, String EMAIL,
            String PASSWORD,Integer WEIGHT_KG, Integer HEIGHT_CM) {

			 this.USERNAME = USERNAME;
			 this.EMAIL = EMAIL;
			 this.PASSWORD = PASSWORD;
			 this.WEIGHT_KG = WEIGHT_KG;
			 this.HEIGHT_CM = HEIGHT_CM;
			 // 기본값
			 this.IS_ACTIVE = 'Y';
			 this.TOTAL_POINTS = 0; 
			 
	}

	public UserDTO() {
		// TODO Auto-generated constructor stub
	}



}
