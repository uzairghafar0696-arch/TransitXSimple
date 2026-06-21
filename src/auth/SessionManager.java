package auth;

import model.User;

public class SessionManager {
    private static User current;
    public static void set(User u)         { current = u; }
    public static User  get()              { return current; }
    public static void  logout()           { current = null; }
}
