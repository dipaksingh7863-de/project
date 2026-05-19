import java.sql.*;

public class dbConnect {
    private static Connection mycon=null;

    public Connection getConnection() throws ClassNotFoundException, SQLException {
        String db="studentdb", user = "root", pass = "1234";
        String url = "jdbc:mysql://localhost:3306/"+db;
        Class.forName("com.mysql.cj.jdbc.Driver");
        Connection conn = DriverManager.getConnection(url,user,pass);
        return conn;
    }
    public static void main(String[] args) {
        try {
            Connection con = new dbConnect().getConnection();
            if (con != null) {
                System.out.println("Connection successful!");
                con.close();  // close the connection after test
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
