
import com.bruh.webserver.MailSender;
import com.bruh.webserver.User;
import com.bruh.webserver.UserManager;

import spark.Request;
import spark.Response;

public class ShapoAPI {
    public static Object loginPost(Request req, Response res) {
        String username = req.queryParams("username");
        String password = req.queryParams("password");

        User user = UserManager.get(username);
        if (user != null && user.getPassword().equals(password)) {
            req.session().attribute("user", username);
            res.redirect("/home");
        } else {
            res.redirect("/login");
        }

        return null;
    }

    public static Object verify(Request req, Response res) {
        String code = req.params(":username") + req.params("code");
        User user = MailSender.getUser(code);
        if (user != null) {
            UserManager.add(user);
            req.session().attribute("user", user.getUsername());
            MailSender.confirmation.put(code, null);
            res.redirect("/home");
        } else {
            res.status(400);
        }

        return null;
    }
}
