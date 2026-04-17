package service;

import exception.NotFoundBankAccountException;
import model.TaiKhoanNganHang;
import model.TaiKhoanThanhToan;
import model.TaiKhoanTietKiem;
import utils.ReadAndWriteFile;
import utils.ValidateUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class TaiKhoanNganHangService {
    private static final String PATH_FILE = "data/bank_accounts.csv";
    private final Scanner scanner = new Scanner(System.in);

    public List<TaiKhoanNganHang> getAllAccounts() {
        List<TaiKhoanNganHang> list = new ArrayList<>();
        List<String> lines = ReadAndWriteFile.readFile(PATH_FILE);

        for (String line : lines) {
            TaiKhoanNganHang taiKhoan = parseLineToAccount(line);
            if (taiKhoan != null) {
                list.add(taiKhoan);
            }
        }

        return list;
    }

    private TaiKhoanNganHang parseLineToAccount(String line) {
        String[] info = line.split(",");

        try {
            if (info.length == 8) {
                return new TaiKhoanTietKiem(
                        Integer.parseInt(info[0].trim()),
                        info[1].trim(),
                        info[2].trim(),
                        info[3].trim(),
                        Double.parseDouble(info[4].trim()),
                        info[5].trim(),
                        Double.parseDouble(info[6].trim()),
                        Integer.parseInt(info[7].trim())
                );
            } else if (info.length == 6) {
                return new TaiKhoanThanhToan(
                        Integer.parseInt(info[0].trim()),
                        info[1].trim(),
                        info[2].trim(),
                        info[3].trim(),
                        info[4].trim(),
                        Double.parseDouble(info[5].trim())
                );
            }
        } catch (Exception e) {
            System.out.println("Bo qua dong du lieu loi: " + line);
        }

        return null;
    }

    private int getNextId() {
        List<TaiKhoanNganHang> list = getAllAccounts();
        if (list.isEmpty()) {
            return 1;
        }
        return list.get(list.size() - 1).getId() + 1;
    }

    private void saveAll(List<TaiKhoanNganHang> list) {
        List<String> lines = new ArrayList<>();
        for (TaiKhoanNganHang tk : list) {
            lines.add(tk.toCSV());
        }
        ReadAndWriteFile.writeFile(PATH_FILE, lines, false);
    }

    public void themMoi() {
        int id = getNextId();

        System.out.println("Chon loai tai khoan:");
        System.out.println("1. Tai khoan tiet kiem");
        System.out.println("2. Tai khoan thanh toan");

        String loai;
        while (true) {
            System.out.print("Nhap lua chon: ");
            loai = scanner.nextLine();
            if (loai.equals("1") || loai.equals("2")) {
                break;
            }
            System.out.println("Lua chon khong hop le. Vui long nhap lai.");
        }

        String maTaiKhoan = inputNonEmpty("Nhap ma tai khoan: ");
        String tenChuTaiKhoan = inputNonEmpty("Nhap ten chu tai khoan: ");
        String ngayTaoTaiKhoan = inputDate("Nhap ngay tao tai khoan (dd/MM/yyyy): ");

        TaiKhoanNganHang taiKhoanMoi;

        if (loai.equals("1")) {
            double soTienGuiTietKiem = inputPositiveDouble("Nhap so tien gui tiet kiem: ");
            String ngayGuiTietKiem = inputDate("Nhap ngay gui tiet kiem (dd/MM/yyyy): ");
            double laiSuat = inputPositiveDouble("Nhap lai suat: ");
            int kyHan = inputPositiveInt("Nhap ky han (so thang): ");

            taiKhoanMoi = new TaiKhoanTietKiem(
                    id, maTaiKhoan, tenChuTaiKhoan, ngayTaoTaiKhoan,
                    soTienGuiTietKiem, ngayGuiTietKiem, laiSuat, kyHan
            );
        } else {
            String soThe = inputPositiveNumberString("Nhap so the: ");
            double soTienTrongTaiKhoan = inputPositiveDouble("Nhap so tien trong tai khoan: ");

            taiKhoanMoi = new TaiKhoanThanhToan(
                    id, maTaiKhoan, tenChuTaiKhoan, ngayTaoTaiKhoan,
                    soThe, soTienTrongTaiKhoan
            );
        }

        List<String> lines = new ArrayList<>();
        lines.add(taiKhoanMoi.toCSV());
        ReadAndWriteFile.writeFile(PATH_FILE, lines, true);

        System.out.println("Them moi thanh cong.");
    }

    public void xoa() {
        while (true) {
            try {
                System.out.print("Nhap ma tai khoan can xoa: ");
                String maTaiKhoan = scanner.nextLine();

                List<TaiKhoanNganHang> list = getAllAccounts();
                TaiKhoanNganHang taiKhoanCanXoa = null;

                for (TaiKhoanNganHang tk : list) {
                    if (tk.getMaTaiKhoan().equals(maTaiKhoan)) {
                        taiKhoanCanXoa = tk;
                        break;
                    }
                }

                if (taiKhoanCanXoa == null) {
                    throw new NotFoundBankAccountException("Tai khoan khong ton tai.");
                }

                System.out.print("Ban co chac chan muon xoa? (Yes/No): ");
                String confirm = scanner.nextLine();

                if (confirm.equalsIgnoreCase("Yes")) {
                    list.remove(taiKhoanCanXoa);
                    saveAll(list);
                    System.out.println("Xoa thanh cong.");
                    hienThiDanhSach();
                } else {
                    System.out.println("Da huy thao tac xoa.");
                }
                break;

            } catch (NotFoundBankAccountException e) {
                System.out.println(e.getMessage());
                System.out.println("Vui long nhap lai.");
            }
        }
    }

    public void hienThiDanhSach() {
        List<TaiKhoanNganHang> list = getAllAccounts();

        if (list.isEmpty()) {
            System.out.println("Danh sach rong.");
            return;
        }

        System.out.println("===== DANH SACH TAI KHOAN NGAN HANG =====");
        for (TaiKhoanNganHang tk : list) {
            System.out.println(tk);
        }
    }

    public void timKiem() {
        String keyword = inputNonEmpty("Nhap tu khoa can tim (ma tai khoan hoac ten chu tai khoan): ");
        List<TaiKhoanNganHang> list = getAllAccounts();
        boolean found = false;

        System.out.println("===== KET QUA TIM KIEM =====");
        for (TaiKhoanNganHang tk : list) {
            if (tk.getMaTaiKhoan().toLowerCase().contains(keyword.toLowerCase())
                    || tk.getTenChuTaiKhoan().toLowerCase().contains(keyword.toLowerCase())) {
                System.out.println(tk);
                found = true;
            }
        }

        if (!found) {
            System.out.println("Khong tim thay tai khoan phu hop.");
        }
    }

    private String inputNonEmpty(String message) {
        while (true) {
            System.out.print(message);
            String value = scanner.nextLine();
            if (ValidateUtils.isNotEmpty(value)) {
                return value.trim();
            }
            System.out.println("Truong nay bat buoc nhap.");
        }
    }

    private String inputDate(String message) {
        while (true) {
            System.out.print(message);
            String value = scanner.nextLine();
            if (!ValidateUtils.isNotEmpty(value)) {
                System.out.println("Truong nay bat buoc nhap.");
                continue;
            }
            if (ValidateUtils.isValidDate(value)) {
                return value.trim();
            }
            System.out.println("Ngay khong dung dinh dang dd/MM/yyyy.");
        }
    }

    private double inputPositiveDouble(String message) {
        while (true) {
            System.out.print(message);
            String value = scanner.nextLine();
            if (!ValidateUtils.isNotEmpty(value)) {
                System.out.println("Truong nay bat buoc nhap.");
                continue;
            }
            if (ValidateUtils.isPositiveDouble(value)) {
                return Double.parseDouble(value);
            }
            System.out.println("Gia tri phai la so duong.");
        }
    }

    private int inputPositiveInt(String message) {
        while (true) {
            System.out.print(message);
            String value = scanner.nextLine();
            if (!ValidateUtils.isNotEmpty(value)) {
                System.out.println("Truong nay bat buoc nhap.");
                continue;
            }
            if (ValidateUtils.isPositiveInteger(value)) {
                return Integer.parseInt(value);
            }
            System.out.println("Gia tri phai la so nguyen duong.");
        }
    }

    private String inputPositiveNumberString(String message) {
        while (true) {
            System.out.print(message);
            String value = scanner.nextLine();
            if (!ValidateUtils.isNotEmpty(value)) {
                System.out.println("Truong nay bat buoc nhap.");
                continue;
            }
            if (ValidateUtils.isPositiveNumberString(value)) {
                return value.trim();
            }
            System.out.println("Gia tri phai la chuoi so duong.");
        }
    }
}