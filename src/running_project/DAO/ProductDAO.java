package running_project.DAO;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import running_project.DTO.ProductDTO;
import running_project.util.DBUtil;


public class ProductDAO {
	
	//재고 감소
	private static final String SQL_UPDATE_STOCK = 
	        "UPDATE PRODUCT_TB SET STOCK_QUANTITY = STOCK_QUANTITY + ? WHERE PRODUCT_ID = ?";
	
	// 판매 중인 모든 상품 조회 (재고 > 0, is_active = 'Y')
	private static final String SQL_SELECT_ALL_AVAILABLE =
	    "SELECT PRODUCT_ID, NAME, DESCRIPTION, POINT_COST, TYPE, STOCK_QUANTITY, IS_ACTIVE " +
	    "FROM PRODUCT_TB " +
	    "WHERE IS_ACTIVE = 'Y' AND STOCK_QUANTITY > 0 " +
	    "ORDER BY PRODUCT_ID ASC"; // 저가 상품 순으로 정렬

	// 특정 상품 상세 조회 (구매 시 정보 확인용)
	private static final String SQL_SELECT_BY_ID =
	    "SELECT * FROM PRODUCT_TB WHERE PRODUCT_ID = ?";

	//재고 감소
	/**
	 * 특정 상품의 재고를 변경합니다. (구매 시 -1, 취소 시 +1)
	 * @param conn Service에서 전달받은 Connection (트랜잭션 공유)
	 * @param productId 재고를 변경할 상품 ID
	 * @param changeAmount 재고 변화량 (구매 시 -1)
	 * @throws SQLException DB 오류 발생 시 Service로 예외 전파
	 */
	public void updateStock(Connection conn, int productId, int changeAmount) throws SQLException {
	    PreparedStatement st = null;
	    
	    try {
	        st = conn.prepareStatement(SQL_UPDATE_STOCK);
	        st.setInt(1, changeAmount); // -1 (감소) 또는 +1 (증가)
	        st.setInt(2, productId);
	        
	        int result = st.executeUpdate();
	        
	        if (result == 0) {
	            // 이 시점에서 재고가 0이 되었거나 상품 ID가 없는 경우
	            throw new SQLException("상품 재고 업데이트 실패: 상품 ID 불일치 또는 동시 접근 문제");
	        }
	    } finally {
	        // Connection은 Service에서 닫으므로 PreparedStatement만 닫습니다.
	        DBUtil.dbDisConnect(null, st, null);
	    }
	}
	
	
	/**
     * 사용자에게 판매 가능한 모든 상품 목록을 조회합니다.
     */
    public List<ProductDTO> selectAvailableProducts() throws SQLException {
        Connection conn = null;
        PreparedStatement st = null;
        ResultSet rs = null;
        List<ProductDTO> productList = new ArrayList<>();

        try {
            conn = DBUtil.dbConnect();
            st = conn.prepareStatement(SQL_SELECT_ALL_AVAILABLE);
            rs = st.executeQuery();

            while (rs.next()) {
                productList.add(makeProductDTO(rs));
            }
        } finally {
            DBUtil.dbDisConnect(conn, st, rs);
        }
        return productList;
    }
    
    /**
     * 특정 상품의 상세 정보를 조회합니다. (구매 로직에서 재고/가격 확인용)
     */
    public ProductDTO selectById(int productId) throws SQLException {
    	Connection conn = null;
        PreparedStatement st = null;
        ResultSet rs = null;
        ProductDTO product = new ProductDTO();

        try {
            conn = DBUtil.dbConnect();
            st = conn.prepareStatement(SQL_SELECT_BY_ID);
            st.setInt(1, productId);
            rs = st.executeQuery();

            if (!rs.next()) {
				System.out.println("해당 productId의 상품이 없습니다.");
				return null;
			}

			product = makeProductDTO(rs); 
			
        } finally {
            DBUtil.dbDisConnect(conn, st, rs);
        }
        return product;
    }

    private ProductDTO makeProductDTO(ResultSet rs) throws SQLException {
        // ... (ResultSet의 데이터를 ProductDTO에 매핑하는 로직 구현) ...
        return ProductDTO.builder()
                .PRODUCT_ID(rs.getInt("PRODUCT_ID"))
                .NAME(rs.getString("NAME"))
                .DESCRIPTION(rs.getString("DESCRIPTION"))
                .POINT_COST(rs.getInt("POINT_COST"))
                .TYPE(rs.getString("TYPE"))
                .STOCK_QUANTITY(rs.getInt("STOCK_QUANTITY"))
                .IS_ACTIVE(rs.getString("IS_ACTIVE").charAt(0))
                .build();
    }

	
}
