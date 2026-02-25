

package stepdefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.And;
import org.junit.Assert;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PurchaseDataComparisonSteps {

    private Connection connection;
    private String pusNum;
    private String pusDte;
    private Integer pusQty;
    private String tpsNum;
    private String tpsDte;
    private Integer tpsDlyQty;
    private String comparisonResult;

    // Database configuration - update with your actual database details
    private static final String DB_URL = "dbc:oracle:thin:@localhost:1521:orcl";
    private static final String DB_USER = "your_username";
    private static final String DB_PASSWORD = "your_password";

    @Given("I have a database connection")
    public void iHaveADatabaseConnection() {
        try {
            // Load JDBC driver (adjust based on your database)
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Establish connection
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            Assert.assertNotNull("Database connection failed", connection);
            System.out.println("Database connection established successfully");
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            Assert.fail("Failed to establish database connection: " + e.getMessage());
        }
    }

    @When("I query PUS_Qty from Purchase table with PUS_Typ {string} and PUS_Dte {string} and PUS_Num {string}")
    public void iQueryPUSQtyFromPurchaseTable(String pusTyp, String pusDteParam, String pusNumParam) {
        String query = "SELECT PUS_Qty, PUS_Num, PUS_Dte FROM Purchase WHERE PUS_Typ = ? AND PUS_Dte = ? AND PUS_Num = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, pusTyp);
            stmt.setString(2, pusDteParam);
            stmt.setString(3, pusNumParam);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                pusQty = rs.getInt("PUS_Qty");
                pusNum = rs.getString("PUS_Num");
                pusDte = rs.getString("PUS_Dte");
                System.out.println("Purchase Table - PUS_Qty: " + pusQty + ", PUS_Num: " + pusNum + ", PUS_Dte: " + pusDte);
            } else {
                Assert.fail("No record found in Purchase table for the given criteria");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            Assert.fail("Error querying Purchase table: " + e.getMessage());
        }
    }

    @And("I query TPS_Dly_Qty from Total_Purchase table with TPS_Dte {string} and TPS_Num {string}")
    public void iQueryTPSDlyQtyFromTotalPurchaseTable(String tpsDteParam, String tpsNumParam) {
        String query = "SELECT TPS_Dly_Qty, TPS_Num, TPS_Dte FROM Total_Purchase WHERE TPS_Dte = ? AND TPS_Num = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, tpsDteParam);
            stmt.setString(2, tpsNumParam);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                tpsDlyQty = rs.getInt("TPS_Dly_Qty");
                tpsNum = rs.getString("TPS_Num");
                tpsDte = rs.getString("TPS_Dte");
                System.out.println("Total_Purchase Table - TPS_Dly_Qty: " + tpsDlyQty + ", TPS_Num: " + tpsNum + ", TPS_Dte: " + tpsDte);
            } else {
                Assert.fail("No record found in Total_Purchase table for the given criteria");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            Assert.fail("Error querying Total_Purchase table: " + e.getMessage());
        }
    }

    @Then("the PUS_Num should match TPS_Num")
    public void thePUSNumShouldMatchTPSNum() {
        Assert.assertNotNull("PUS_Num is null", pusNum);
        Assert.assertNotNull("TPS_Num is null", tpsNum);
        Assert.assertEquals("PUS_Num and TPS_Num do not match", pusNum, tpsNum);
        System.out.println("PUS_Num matches TPS_Num: " + pusNum);
    }

    @And("the PUS_Dte should match TPS_Dte")
    public void thePUSDteShouldMatchTPSDte() {
        Assert.assertNotNull("PUS_Dte is null", pusDte);
        Assert.assertNotNull("TPS_Dte is null", tpsDte);
        Assert.assertEquals("PUS_Dte and TPS_Dte do not match", pusDte, tpsDte);
        System.out.println("PUS_Dte matches TPS_Dte: " + pusDte);
    }

    @And("the comparison result should be {string}")
    public void theComparisonResultShouldBe(String expectedResult) {
        // Perform the comparison logic
        if (pusNum != null && tpsNum != null && pusNum.equals(tpsNum) &&
                pusDte != null && tpsDte != null && pusDte.equals(tpsDte)) {
            comparisonResult = "Success";
        } else {
            comparisonResult = "Failed";
        }

        Assert.assertEquals("Comparison result mismatch", expectedResult, comparisonResult);
        System.out.println("Comparison Result: " + comparisonResult);

        // Close the database connection
        closeConnection();
    }

    private void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
