public class Admin extends User {
    public Admin() { super(); }

    public Admin(String name, String login, String password) {
        super(name, login, password, true);
    }
}
