public class User {
    public String name;
    public String login;
    public String password;
    public boolean isAdmin;

    public User() {}

    public User(String name, String login, String password, boolean isAdmin) {
        this.name = name;
        this.login = login;
        this.password = password;
        this.isAdmin = isAdmin;
    }
    // Проверка пароля
    public boolean checkPassword(String pwd) {
        return password != null && password.equals(pwd);
    }
}
