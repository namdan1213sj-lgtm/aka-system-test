package aka.ui.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import aka.ui.base.BaseUiTest;
import aka.ui.pages.AddContactPage;
import aka.ui.pages.ContactDetailsPage;
import aka.ui.pages.ContactListPage;
import aka.ui.pages.EditContactPage;
import aka.ui.pages.LoginPage;

public class ContactCrudUiTest extends BaseUiTest {

    @Test(groups = { "smoke", "ui" }, description = "Kiểm thử đầy đủ luồng CRUD (Create - Read - Update - Delete) trên giao diện Contact")
    public void testContactFullCrudFlow() {
        String uniqueEmail = "aka.crud." + System.currentTimeMillis() + "@example.com";

        // 1. Đăng ký tài khoản sạch cho phiên CRUD
        LoginPage loginPage = new LoginPage(driver(), waitFor()).open(BASE_URL);
        loginPage.clickSignUp().register("Admin", "Tester", uniqueEmail, "Crud@12345");

        ContactListPage contactListPage = new ContactListPage(driver(), waitFor());
        Assert.assertTrue(contactListPage.isLoaded());

        // 2. CREATE: Thêm mới Contact
        AddContactPage addContactPage = contactListPage.clickAddContact();
        addContactPage.createContact(
                "An",
                "Nguyen",
                "1999-05-15",
                "an.nguyen@example.com",
                "0901234567",
                "Ha Noi",
                "Vietnam");

        // 3. READ: Kiểm tra xuất hiện trong danh sách & mở trang chi tiết
        Assert.assertTrue(contactListPage.hasContactNamed("An Nguyen"),
                "Contact vừa tạo phải xuất hiện trong Contact List");
        ContactDetailsPage detailsPage = contactListPage.openContactByName("An Nguyen").waitUntilLoaded();
        Assert.assertEquals(detailsPage.getFirstName(), "An");
        Assert.assertEquals(detailsPage.getLastName(), "Nguyen");
        Assert.assertEquals(detailsPage.getPhone(), "0901234567");
        Assert.assertEquals(detailsPage.getCity(), "Ha Noi");

        // 4. UPDATE: Chỉnh sửa thông tin Contact
        EditContactPage editPage = detailsPage.clickEdit();
        detailsPage = editPage.updateContact("Binh", "0987654321", "Da Nang");

        Assert.assertEquals(detailsPage.getFirstName(), "Binh");
        Assert.assertEquals(detailsPage.getPhone(), "0987654321");
        Assert.assertEquals(detailsPage.getCity(), "Da Nang");

        // 5. DELETE: Xóa Contact & xác nhận không còn trong danh sách
        contactListPage = detailsPage.clickDeleteAndConfirm();
        Assert.assertTrue(contactListPage.isLoaded());
        Assert.assertFalse(contactListPage.hasContactNamed("Binh Nguyen"),
                "Contact sau khi xóa không được xuất hiện lại trong Contact List");
    }

    @Test(groups = { "ui" }, description = "Kiểm thử validation khi tạo mới Contact bỏ trống họ và tên")
    public void testCreateContactMissingRequiredNameShowsError() {
        String uniqueEmail = "aka.val." + System.currentTimeMillis() + "@example.com";

        LoginPage loginPage = new LoginPage(driver(), waitFor()).open(BASE_URL);
        loginPage.clickSignUp().register("Val", "Tester", uniqueEmail, "Val@12345");

        ContactListPage contactListPage = new ContactListPage(driver(), waitFor());
        Assert.assertTrue(contactListPage.isLoaded());

        AddContactPage addContactPage = contactListPage.clickAddContact();
        addContactPage.createContact("", "", "", "missing@example.com", "0901112222", "HCM", "Vietnam");

        String error = addContactPage.getErrorMessage();
        Assert.assertTrue(error.contains("firstName") || error.contains("required"),
                "Thông báo lỗi validation thực tế: " + error);
    }
}
