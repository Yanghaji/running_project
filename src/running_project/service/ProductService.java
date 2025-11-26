package running_project.service;

import java.sql.SQLException;
import java.util.List;

import running_project.DAO.ProductDAO;
import running_project.DTO.ProductDTO;
import running_project.DTO.UserDTO;

public class ProductService {
    
    private final ProductDAO productDAO = new ProductDAO();
    private final PointService pointService = new PointService(); // 트랜잭션 의존성

    /**
     * 판매 가능한 모든 상품 목록을 조회합니다.
     */
    public List<ProductDTO> getAvailableProducts() throws SQLException {
        return productDAO.selectAvailableProducts();
    }

    /**
     * 상품 구매 트랜잭션: 재고 확인, 잔액 확인, 포인트 차감, 재고 감소를 통합합니다.
     */
    public String purchaseItem(UserDTO user, int productId) throws SQLException {
        
        // 1. 상품 정보 및 재고 확인
        ProductDTO product = productDAO.selectById(productId);
        if (product == null || product.getIS_ACTIVE() == 'N') {
            return "※※※존재하지 않거나 판매 중지된 상품입니다.※※※";
        }
        if (product.getSTOCK_QUANTITY() <= 0) {
            return "※※※재고가 부족합니다.※※※";
        }
        
        // 2. 잔액 확인
        if (user.getTOTAL_POINTS() < product.getPOINT_COST()) {
            return "※※※잔액이 부족합니다. (필요 포인트: " + product.getPOINT_COST() + ")※※※";
        }

        // 3. 트랜잭션 실행 (PointService에 위임)
        pointService.usePointsTransaction(user, product);
        
        
        return "구매 성공! 포인트 " + product.getPOINT_COST() + "점이 차감되었습니다.";
    }
}
