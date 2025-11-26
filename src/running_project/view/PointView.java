package running_project.view;

import java.util.List;

import running_project.DTO.PointDTO;
import running_project.DTO.ProductDTO;

public class PointView {
    public static void menu() {
        System.out.println("\n========== 구매/포인트 메뉴 ==========");
        System.out.println("1. 포인트 거래 내역 조회");
        System.out.println("2. 상품 조회 | 3. 상품 구매 | 0. 이전 메뉴");
        System.out.println("==================================");
        System.out.print("작업선택>>");
    }

    public static void displayHistory(List<PointDTO> historyList) {
        if (historyList == null || historyList.isEmpty()) {
            System.out.println("----------------------------------");
            System.out.println("조회된 포인트 거래 내역이 없습니다.");
            System.out.println("----------------------------------");
            return;
        }

        System.out.println("\n============ 포인트 거래 내역 (총 " + historyList.size() + "건) ============");
        System.out.printf("%-5s | %-10s | %-8s | %-10s | %s\n", 
                          "ID", "일자", "유형", "변동량", "누적 잔액");
        System.out.println("--------------------------------------------------");
        
        for (PointDTO point : historyList) {
            String type = point.getTRANSACTION_TYPE().equals("EARN") ? "적립" : "사용";
            
            System.out.printf("%-5d | %-10s | %-8s | %-10d | %d\n", 
                              point.getTRANSACTION_ID(), 
                              point.getTRANSACTION_DATE().toString().substring(0, 10), // 날짜만 간략 표시
                              type, 
                              point.getPOINTS_CHANGE(), 
                              point.getCUMULATIVE_POINTS());
        }
        System.out.println("==================================================");
    }
    
    
    
   
    public static void displayProducts(List<ProductDTO> products, int userTotalPoints) {
        System.out.println("\n========= 판매 상품 목록 (잔액: " + userTotalPoints + "점) =========");
        if (products.isEmpty()) {
            System.out.println("현재 판매 가능한 상품이 없습니다.");
            return;
        }
        
        // 1. 헤더 출력: 각 열의 최대 폭을 고려하여 지정
        // %-5s: ID (5칸 좌측 정렬)
        // %-25s: 상품명 (한글 포함 넉넉하게 25칸 좌측 정렬)
        // %-10s: 가격(P) (10칸 좌측 정렬)
        // %s: 재고
        System.out.printf("%-5s | %-25s | %-10s | %s\n", 
                          "ID", "상품명", "가격(P)", "재고");
        System.out.println("---------------------------------------------------------"); // 구분선 길이 조정
        
        for (ProductDTO p : products) {
            String stock = (p.getSTOCK_QUANTITY() > 0) ? String.valueOf(p.getSTOCK_QUANTITY()) + "개" : "재고 없음";
            
            // 2. 데이터 출력: 헤더와 동일한 폭으로 지정
            System.out.printf("%-5d | %-25s | %-10d | %s\n", 
			            		p.getPRODUCT_ID(), 
			                    p.getNAME(), 
			                    p.getPOINT_COST(), 
			                    stock); // 재고
        }
        System.out.println("=========================================================");
    }
}