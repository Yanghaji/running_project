package running_project.DTO;

import java.util.Date;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;
import lombok.ToString;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Getter @Setter
public class PointDTO {
	private Integer TRANSACTION_ID;
	@NonNull private Integer USER_ID;
	@NonNull private String TRANSACTION_TYPE; // 'EARN' (적립) or 'PURCHASE' (사용)
	@NonNull private Integer POINTS_CHANGE; // 적립은 양수(+), 사용은 음수(-)
	private Date TRANSACTION_DATE;
	
	// 상호 배타적 NULLABLE 필드
	private Integer RELATED_RUN_ID;
	private Integer RELATED_PRODUCT_ID;
	@NonNull private Integer CUMULATIVE_POINTS; // 거래 후 누적 포인트
}
