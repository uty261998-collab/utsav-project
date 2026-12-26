import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class GetOTP {
    public static void main(String[] args) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/utsavpath", "root", "root123");
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT otp_code, mobile_number FROM otp_records ORDER BY created_at DESC LIMIT 1");
            if (rs.next()) {
                System.out.println("LATEST OTP: " + rs.getString("otp_code") + " for " + rs.getString("mobile_number"));
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
