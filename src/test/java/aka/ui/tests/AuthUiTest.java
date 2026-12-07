package aka.ui.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import aka.ui.base.BaseUiTest;
import aka.ui.pages.ContactListPage;
import aka.ui.pages.LoginPage;
import aka.ui.pages.RegisterPage;

public class AuthUiTest extends BaseUiTest {

    @Test(groups = { "smoke", "ui" }, description = "Kiểm thử tự động đăng ký tài khoản mới thành công")
    public void testRegisterNewUserSuccess() {
        String uniqueEmail = "aka.test." + System.currentTimeMillis() + "@example.com";

        LoginPage loginPage = new LoginPage(driver(), waitFor()).open(BASE_URL);
        RegisterPage registerPage = loginPage.clickSignUp();
        registerPage.register("Nguyen", "Van A", uniqueEmail, "Test@12345");

        ContactListPage contactListPage = new ContactListPage(driver(), waitFor());
        Assert.assertTrue(contactListPage.isLoaded(), "Sau khi đăng ký phải chuyển vào trang Contact List");
    }

    @Test(groups = { "smoke", "ui" }, description = "Kiểm thử tự động đăng xuất và đăng nhập lại bằng tài khoản hợp lệ")
    public void testLoginValidUserSuccess() {
        String uniqueEmail = "aka.login." + System.currentTimeMillis() + "@example.com";
        String password = "Password@123";

        LoginPage loginPage = new LoginPage(driver(), waitFor()).open(BASE_URL);
        loginPage.clickSignUp().register("Tran", "Thi B", uniqueEmail, password);

        ContactListPage contactListPage = new ContactListPage(driver(), waitFor());
        Assert.assertTrue(contactListPage.isLoaded());

        LoginPage returnedLogin = contactListPage.logout();
        Assert.assertTrue(returnedLogin.isAtLoginPage(), "Sau khi đăng xuất phải quay về trang Login");

        returnedLogin.login(uniqueEmail, password);
        Assert.assertTrue(new ContactListPage(driver(), waitFor()).isLoaded(),
                "Đăng nhập đúng tài khoản phải vào được Contact List");
    }

    @Test(groups = { "ui" }, description = "Kiểm thử đăng nhập sai mật khẩu hiển thị thông báo lỗi")
    public void testLoginInvalidPasswordShowsError() {
        LoginPage loginPage = new LoginPage(driver(), waitFor()).open(BASE_URL);
        loginPage.login("nonexistent.user@example.com", "WrongPass123");

        String error = loginPage.getErrorMessage();
        Assert.assertTrue(error.contains("Incorrect username or password"),
                "Thông báo lỗi thực tế: " + error);
    }
}
