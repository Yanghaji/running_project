package running_project.controller;

import java.util.Scanner;
import java.sql.SQLException;
import java.util.List;

import running_project.DTO.PointDTO;
import running_project.DTO.ProductDTO;
import running_project.DTO.UserDTO;
import running_project.common.ControllerInterface;
import running_project.service.PointService;
import running_project.service.ProductService;
import running_project.view.PointView;

public class PointController implements ControllerInterface {
    
    private final PointService pointService = new PointService();
    private final ProductService productService = new ProductService(); 
    
    @Override
    public boolean execute(Scanner sc, UserDTO user) {
        boolean isStop = false;
        
        while(!isStop)
        {
            PointView.menu(); // 메뉴 출력
            int job = sc.nextInt();
            sc.nextLine(); // 버퍼 비우기 

            
            switch (job) {
            case 1 -> {f_selectHistory(user);}
            case 2 -> {f_selectProducts(user);}
            case 3 -> {f_purchaseItem(sc, user);}
            case 0 -> { isStop = true;}
            default -> {System.out.println("잘못된 메뉴 입력");}
            }

        } //while
        return false;
    }

 // --- 2. 상품 조회 기능 구현 ---
    private List<ProductDTO> f_selectProducts(UserDTO user) {
        try {
            // Service 호출하여 판매 가능한 상품 목록 가져오기
            List<ProductDTO> products;
            products = productService.getAvailableProducts();
			// View를 통해 출력 (PointView에 displayProducts 메서드 추가 필요)
            PointView.displayProducts(products, user.getTOTAL_POINTS());
            return products;
        } catch (SQLException e) {
            System.out.println("※※※상품 목록 조회 중 오류가 발생했습니다: " + e.getMessage()+"※※※");
            return null; // 오류 발생 시 null 반환
        }
    }

    // --- 3. 상품 구매 기능 구현 ---
    private void f_purchaseItem(Scanner sc, UserDTO user) {
    	// 1. 상품 목록을 조회하고 반환받습니다. (Controller 내부 호출)
        List<ProductDTO> products = f_selectProducts(user); 

        // ★ 2. 목록이 없거나 (null) 비어있으면 (empty) 즉시 종료합니다. ★
        if (products == null || products.isEmpty()) {
            System.out.println("!구매 기능을 종료합니다.");
            return; 
        }

     // 3. 목록이 있을 경우에만 ID 입력 프롬프트를 실행합니다.
        System.out.print("구매할 상품 ID 입력>> ");
        if (!sc.hasNextInt()) {
            sc.nextLine(); 
            System.out.println("※※※상품 ID는 숫자로 입력해주세요.※※※");
            return;
        }
        int productId = sc.nextInt();
        sc.nextLine();
        
        try {
            // Service 호출 (가장 복잡한 트랜잭션)
            String resultMsg = productService.purchaseItem(user, productId);
            
            System.out.println(resultMsg);
            
        } catch (SQLException e) {
            System.out.println("※※※구매 트랜잭션 중 오류 발생: " + e.getMessage()+"※※※");
        }
    }

	/**
     * 포인트 거래 내역 조회 기능을 실행합니다.
     */
    private void f_selectHistory(UserDTO user) {
        try {
            // Service를 호출하여 모든 포인트 거래 내역 목록을 가져옵니다.
            List<PointDTO> historyList = pointService.selectPointHistory(user.getUSER_ID());
            
            // View를 통해 결과 출력
            PointView.displayHistory(historyList);
            
        } catch (Exception e) {
            System.out.println("※※※거래 내역 조회 중 오류가 발생했습니다: " + e.getMessage()+"※※※");
        }
    }
    
    
    
}
