package com.fruitshop.service;

import com.fruitshop.model.Order;
import com.fruitshop.model.OrderItem;
import com.fruitshop.model.PaymentStatus;
import com.fruitshop.model.User;
import jakarta.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

/**
 * Sends transactional emails for FreshCart. Every method is best-effort: a missing or
 * misconfigured SMTP server logs a warning but never throws, so the registration / order
 * flows keep working even when email can't be delivered.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEE, d MMM yyyy");

    private final JavaMailSender mailSender;

    @Value("${app.mail.from:no-reply@fruitshop.com}")
    private String from;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /* ------------------------------------------------------------------ */
    /*  Public API                                                         */
    /* ------------------------------------------------------------------ */

    /** Account-creation OTP (sent only while a new account is being registered). */
    public void sendOtpEmail(String to, String otp) {
        String body = shell("Verify your email",
                "<p style='" + P + "'>Welcome to FreshCart! Use the one-time code below to finish creating your account. "
                        + "It stays valid for a few minutes — please don't share it with anyone.</p>"
                        + codeBox(otp));
        send(to, "Verify your FreshCart account", body, "registration OTP");
    }

    /** Order confirmation with every item listed (sent once the order is confirmed/paid). */
    public void sendOrderConfirmation(Order order) {
        if (order == null || order.getUser() == null) return;
        User user = order.getUser();

        StringBuilder rows = new StringBuilder();
        for (OrderItem item : order.getItems()) {
            rows.append("<tr>")
                .append("<td style='" + TD + "'><strong style='color:#14532d'>").append(esc(item.getFruitName()))
                .append("</strong></td>")
                .append("<td style='" + TD + "text-align:right;white-space:nowrap'>").append(qty(item.getQuantityKg()))
                .append(" kg</td>")
                .append("<td style='" + TD + "text-align:right;white-space:nowrap'>").append(inr(item.getPricePerKg()))
                .append("/kg</td>")
                .append("<td style='" + TD + "text-align:right;white-space:nowrap'><strong>").append(inr(item.getLineTotal()))
                .append("</strong></td>")
                .append("</tr>");
        }

        String totals =
                summaryRow("Subtotal", inr(order.getSubtotal()), false)
                + (order.getDiscount() != null && order.getDiscount().signum() > 0
                        ? summaryRow("Discount" + (order.getCouponCode() != null ? " (" + esc(order.getCouponCode()) + ")" : ""),
                            "−" + inr(order.getDiscount()), false) : "")
                + summaryRow("Delivery", order.getDeliveryFee() != null && order.getDeliveryFee().signum() == 0
                        ? "Free" : inr(order.getDeliveryFee()), false)
                + summaryRow("Total", inr(order.getTotalAmount()), true);

        String body = shell("Your order is confirmed",
                "<p style='" + P + "'>Hi " + esc(firstName(user)) + ", thanks for shopping with FreshCart! "
                        + "Your order has been confirmed and is being prepared. Here are the details:</p>"
                        + "<p style='" + MUTED + "'>Order number: <strong style='color:#14532d'>"
                        + esc(order.getOrderNumber()) + "</strong> &nbsp;·&nbsp; Payment: "
                        + esc(paymentLabel(order)) + "</p>"
                        + "<table role='presentation' width='100%' cellpadding='0' cellspacing='0' "
                        + "style='border-collapse:collapse;margin:18px 0;border:1px solid #d6e3d0;border-radius:12px;overflow:hidden'>"
                        + "<thead><tr>"
                        + "<th style='" + TH + "'>Item</th>"
                        + "<th style='" + TH + "text-align:right'>Qty</th>"
                        + "<th style='" + TH + "text-align:right'>Price</th>"
                        + "<th style='" + TH + "text-align:right'>Amount</th>"
                        + "</tr></thead><tbody>" + rows + "</tbody></table>"
                        + "<table role='presentation' width='100%' cellpadding='0' cellspacing='0' "
                        + "style='border-collapse:collapse;margin:0 0 6px'>" + totals + "</table>"
                        + shippingBlock(order)
                        + "<p style='" + MUTED + "'>You can track this order anytime from <em>My Orders</em> in your account.</p>");
        send(user.getEmail(), "Your FreshCart order is confirmed 🧺", body, "order confirmation");
    }

    /** Cancellation summary (sent when an order is cancelled by the customer or admin). */
    public void sendOrderCancellation(Order order) {
        if (order == null || order.getUser() == null) return;
        User user = order.getUser();

        boolean wasPaid = order.getPaymentStatus() == PaymentStatus.PAID;
        String refundNote = wasPaid
                ? "<p style='" + P + "'>Your payment of <strong style='color:#14532d'>" + inr(order.getTotalAmount())
                    + "</strong> will be refunded to your original payment method within 5–7 business days.</p>"
                : "<p style='" + P + "'>No payment was captured for this order, so there's nothing to refund.</p>";

        String details =
                "<table role='presentation' width='100%' cellpadding='0' cellspacing='0' "
                + "style='border-collapse:collapse;margin:18px 0;border:1px solid #d6e3d0;border-radius:12px;overflow:hidden'>"
                + row("Order number", "<strong style='color:#14532d'>" + esc(order.getOrderNumber()) + "</strong>")
                + row("Placed on", order.getPlacedAt() != null ? order.getPlacedAt().format(DATE) : "—")
                + row("Items", order.getItems().size() + " item(s)")
                + row("Order total", inr(order.getTotalAmount()))
                + row("Status", "<span style='display:inline-block;padding:5px 12px;border-radius:999px;"
                        + "background:#f3e0db;color:#b4452f;font-size:12px;font-weight:700;text-transform:uppercase;"
                        + "letter-spacing:.04em'>Cancelled</span>")
                + "</table>";

        String body = shell("Your order has been cancelled",
                "<p style='" + P + "'>Hi " + esc(firstName(user)) + ", we've cancelled your order as requested. "
                        + "Here's a summary for your records:</p>"
                        + details
                        + refundNote
                        + "<p style='" + P + "'>We're sorry to see this order go, and we hope to serve you fresh fruit again soon. "
                        + "If you didn't request this cancellation, please reply to this email right away.</p>"
                        + "<p style='" + P + "'>Warm regards,<br><strong style='color:#14532d'>The FreshCart Team</strong></p>");
        send(user.getEmail(), "Your FreshCart order has been cancelled", body, "order cancellation");
    }

    /* ------------------------------------------------------------------ */
    /*  Sending + HTML helpers                                             */
    /* ------------------------------------------------------------------ */

    private void send(String to, String subject, String html, String label) {
        if (to == null || to.isBlank()) return;
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
            try {
                helper.setFrom(from, "FreshCart");
            } catch (UnsupportedEncodingException e) {
                helper.setFrom(from);
            }
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
            log.info("{} email sent to {}", label, to);
        } catch (Exception e) {
            log.warn("Could not send {} email to {} ({}). Check SMTP settings in application.properties.",
                    label, to, e.getMessage());
        }
    }

    private String shippingBlock(Order order) {
        if (order.getShippingName() == null) return "";
        StringBuilder addr = new StringBuilder();
        addr.append(esc(order.getShippingLine1()));
        if (order.getShippingLine2() != null && !order.getShippingLine2().isBlank()) {
            addr.append(", ").append(esc(order.getShippingLine2()));
        }
        addr.append(", ").append(esc(order.getShippingCity())).append(", ")
            .append(esc(order.getShippingState())).append(" ").append(esc(order.getShippingPincode()));
        return "<p style='" + MUTED + "'><strong style='color:#14532d'>Delivering to:</strong> "
                + esc(order.getShippingName()) + " · " + addr + "</p>";
    }

    // Inline styles (email clients ignore <style>/external CSS, so everything is inlined).
    private static final String P = "margin:0 0 14px;color:#1a2422;font-size:15px;line-height:1.6";
    private static final String MUTED = "margin:0 0 14px;color:#4b5d50;font-size:13px;line-height:1.6";
    private static final String TH = "padding:11px 14px;background:#166534;color:#dcfce7;font-size:11px;"
            + "letter-spacing:.05em;text-transform:uppercase;text-align:left";
    private static final String TD = "padding:13px 14px;border-top:1px solid #d6e3d0;color:#1a2422;font-size:14px;";

    private String summaryRow(String label, String value, boolean strong) {
        String labelStyle = "padding:8px 14px;color:" + (strong ? "#14532d" : "#4b5d50") + ";font-size:"
                + (strong ? "15px" : "14px") + ";" + (strong ? "font-weight:700;border-top:1px solid #d6e3d0;" : "");
        String valueStyle = "padding:8px 14px;text-align:right;color:#14532d;font-size:"
                + (strong ? "18px" : "14px") + ";font-weight:" + (strong ? "700" : "600") + ";"
                + (strong ? "border-top:1px solid #d6e3d0;" : "");
        return "<tr><td style='" + labelStyle + "'>" + esc(label) + "</td>"
                + "<td style='" + valueStyle + "'>" + value + "</td></tr>";
    }

    private String row(String label, String value) {
        return "<tr>"
                + "<td style='" + TD + "color:#4b5d50;font-size:13px;width:42%'>" + esc(label) + "</td>"
                + "<td style='" + TD + "text-align:right'>" + value + "</td>"
                + "</tr>";
    }

    /** Wrap content in the FreshCart branded shell. */
    private String shell(String heading, String inner) {
        return "<div style='margin:0;padding:24px;background:#f1f8f1;font-family:Helvetica,Arial,sans-serif'>"
                + "<table role='presentation' width='100%' cellpadding='0' cellspacing='0' style='max-width:560px;margin:0 auto'>"
                + "<tr><td style='padding:6px 6px 18px'>"
                + "<span style='font-size:22px;font-weight:bold;color:#14532d'>🍏 FreshCart</span>"
                + "</td></tr>"
                + "<tr><td style='background:#ffffff;border:1px solid #d6e3d0;border-radius:18px;padding:34px 30px'>"
                + "<h1 style='margin:0 0 16px;font-size:23px;color:#14532d;font-weight:bold'>" + esc(heading) + "</h1>"
                + inner
                + "</td></tr>"
                + "<tr><td style='padding:18px 8px;color:#4b5d50;font-size:12px;text-align:center'>"
                + "FreshCart · Fresh fruit, delivered<br>"
                + "This is an automated message — please keep it for your records."
                + "</td></tr>"
                + "</table></div>";
    }

    private String codeBox(String code) {
        return "<div style='margin:22px 0;text-align:center'>"
                + "<span style='display:inline-block;padding:16px 30px;background:#f1f8f1;border:1px dashed #22c55e;"
                + "border-radius:12px;font-size:30px;font-weight:bold;letter-spacing:8px;color:#14532d'>"
                + esc(code) + "</span></div>";
    }

    /* ------------------------------------------------------------------ */
    /*  Small utilities                                                    */
    /* ------------------------------------------------------------------ */

    private static String firstName(User u) {
        if (u == null || u.getFullName() == null || u.getFullName().isBlank()) return "there";
        return u.getFullName().trim().split("\\s+")[0];
    }

    private static String paymentLabel(Order order) {
        String method = order.getPaymentMethod() == null ? "" : order.getPaymentMethod().name();
        String status = order.getPaymentStatus() == null ? "" : order.getPaymentStatus().name();
        if ("COD".equals(method)) return "Cash on Delivery";
        return "Online (" + status.toLowerCase() + ")";
    }

    private static String inr(BigDecimal amount) {
        BigDecimal v = amount == null ? BigDecimal.ZERO : amount;
        return "₹" + String.format("%,.2f", v);
    }

    private static String qty(BigDecimal amount) {
        if (amount == null) return "0";
        return amount.stripTrailingZeros().toPlainString();
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
