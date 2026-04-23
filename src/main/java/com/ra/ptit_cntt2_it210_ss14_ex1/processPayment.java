package com.ra.ptit_cntt2_it210_ss14_ex1;

import jakarta.transaction.Transaction;
import jakarta.websocket.Session;
import org.springframework.data.jpa.provider.HibernateUtils;

public class processPayment {
    public void processPayment(Long orderId, Long walletId, double totalAmount) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction transaction = null;

        try {

            transaction = session.beginTransaction();


            Order order = session.get(Order.class, orderId);
            if (order == null) throw new Exception("Đơn hàng không tồn tại");

            order.setStatus("PAID");
            session.update(order);



            if (true) {
                throw new RuntimeException("Kết nối đến cổng thanh toán thất bại!");
            }


            Wallet wallet = session.get(Wallet.class, walletId);
            if (wallet == null) throw new Exception("Ví không tồn tại");

            if (wallet.getBalance() < totalAmount) {
                throw new RuntimeException("Số dư không đủ để thanh toán");
            }

            wallet.setBalance(wallet.getBalance() - totalAmount);
            session.update(wallet);


            transaction.commit();
            System.out.println("Thanh toán thành công!");

        } catch (Exception e) {

            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("Lỗi hệ thống: " + e.getMessage() + ". Đã hoàn tác giao dịch.");
        } finally {
            session.close();
        }
    }
}
