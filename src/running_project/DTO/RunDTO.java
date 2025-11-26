package running_project.DTO;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;
import lombok.ToString;

@NoArgsConstructor
@ToString
@Getter @Setter
public class RunDTO {
	
	// DB Sequence가 채움
    private Integer RUN_ID;
    
    // Service에서 계산하여 채움 (초기에는 null 허용)
    private Integer DURATION_SECONDS;
    private Integer EARNED_POINTS;
    
    // DB/Service에서 계산되므로 @NonNull 제거
    private Integer CALORIES_BURNED; 
    
    // 필수 사용자 입력 항목 (@NonNull 유지)
    @NonNull private Integer USER_ID;
    @NonNull private Date START_TIME;
    @NonNull private Date END_TIME;
    @NonNull private Double DISTANCE_KM; // 사용자가 입력하는 거리
    
    // 사용자가 직접 입력하는 필수 항목만 포함하는 생성자를 만듭니다.
    public RunDTO(Integer USER_ID,  Date START_TIME,  Date END_TIME,  double DISTANCE_KM) {
        this.USER_ID = USER_ID;
        this.START_TIME = START_TIME;
        this.END_TIME = END_TIME;
        this.DISTANCE_KM = DISTANCE_KM;
    }
}
