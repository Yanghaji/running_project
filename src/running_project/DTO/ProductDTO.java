package running_project.DTO;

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
public class ProductDTO {
	private Integer PRODUCT_ID;
	@NonNull private String NAME;
	private String DESCRIPTION;
	@NonNull private Integer POINT_COST;  // 구매에 필요한 포인트
	@NonNull private String TYPE;   // 'COUPON', 'ITEM' 등
	@NonNull private Integer STOCK_QUANTITY; // 재고 수량
	@NonNull private Character IS_ACTIVE; // 'Y' 또는 'N' (판매 가능 여부)
}
