package com.fmi.cooking.recipes.util;

public class Constants {

    public static final String USER_DEACTIVATED = "User '%s' is deactivated.";
    public static final String USER_ID_NULL = "User Id cannot be null";
    public static final String USERNAME_NULL_OR_BLANK = "Username cannot be null or blank.";
    public static final String USER_WITH_ID_NOT_FOUND = "User with Id '%d' cannot be found.";
    public static final String USER_WITH_USERNAME_NOT_FOUND = "User with username '%s' cannot be found.";
    public static final String USER_ALREADY_EXISTS = "User with username '%s' already exists";
    public static final String USER_REQUEST_NULL = "User request cannot be null.";
    public static final String CANNOT_CREATE_USER = "User cannot create users.";
    public static final String CANNOT_DELETE_ADMIN = "Admins cannot be deleted.";
    public static final String CANNOT_EDIT_ADMIN = "Admin cannot edit other admins.";

    public static final String RECIPE_ID_NULL = "Recipe Id cannot be null";
    public static final String RECIPE_NOT_FOUND = "Recipe with Id '%d' cannot be found.";
    public static final String RECIPE_REQUEST_NULL = "Recipe request cannot be null.";
    public static final String CANNOT_CREATE_RECIPE = "User cannot create recipes.";
    public static final String CANNOT_EDIT_RECIPE = "User cannot edit this recipe.";
    public static final String CANNOT_DELETE_RECIPE = "User cannot delete this recipe.";

    public static final String DEFAULT_MALE_AVATAR_PROFILE_PICTURE = "https://i.pinimg.com/1200x/5e/2d/55/5e2d553d7047caeaf19eca40d36cea19.jpg";
    public static final String DEFAULT_FEMALE_AVATAR_PROFILE_PICTURE = "https://i.pinimg.com/736x/c4/8b/a1/c48ba140c62b9ec63946113942e0097b.jpg";

    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
    public static final int BEARER_TOKEN_BEGIN_INDEX = 7;
    public static final String UNABLE_TO_GET_JWT_TOKEN = "Unable to get JWT token.";
    public static final String EXPIRED_JWT_TOKEN = "JWT token has expired.";
    public static final String WRONG_JWT_PREFIX = "JWT token does not begin with 'Bearer ' prefix.";

    public static final String ADMIN_DISPLAY_NAME = "Admin";
    public static final String ADMIN_USERNAME = "admin";

    public static final String ROLE_PREFIX = "ROLE_";

    private Constants() {
    }
}
