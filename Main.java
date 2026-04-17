import service.TaiKhoanNganHangService;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        TaiKhoanNganHangService service = new TaiKhoanNganHangService();

        while (true) {
            System.out.println("\n--- CHUONG TRINH QUAN LY TAI KHOAN NGAN HANG ---");
            System.out.println("1. Them moi");
            System.out.println("2. Xoa");
            System.out.println("3. Xem danh sach cac tai khoan ngan hang");
            System.out.println("4. Tim kiem");
            System.out.println("5. Thoat");
            System.out.print("Chon chuc nang: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    service.themMoi();
                    break;
                case "2":
                    service.xoa();
                    break;
                case "3":
                    service.hienThiDanhSach();
                    break;
                case "4":
                    service.timKiem();
                    break;
                case "5":
                    System.out.println("Thoat chuong trinh.");
                    return;
                default:
                    System.out.println("Lua chon khong hop le.");
            }
        }
    }
}