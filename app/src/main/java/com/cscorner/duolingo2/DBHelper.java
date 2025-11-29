package com.cscorner.duolingo2;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "DUOLINGO.db";
    private static final int DATABASE_VERSION = 1;

    // Table and column names
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_FULLNAME = "fullname";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_MOBILE = "mobile";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD = "password";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * Called when the database is created for the first time.
     * Creates the users table.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_FULLNAME + " TEXT, "
                + COLUMN_EMAIL + " TEXT UNIQUE, "
                + COLUMN_MOBILE + " TEXT, "
                + COLUMN_USERNAME + " TEXT UNIQUE, "
                + COLUMN_PASSWORD + " TEXT"
                + ")";
        db.execSQL(CREATE_USERS_TABLE);
    }

    /**
     * Called when the database needs to be upgraded.
     * Drops the existing table and recreates it.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    /**
     * Hashes the password using SHA-256.
     * @param password The plain text password.
     * @return The hashed password as a hex string.
     */
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashed) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            Log.e("DBHelper", "SHA-256 algorithm not found", e);
            return password; // fallback: store password as plain text (not recommended)
        }
    }

    /**
     * Adds a new user to the database.
     * @return true if insertion was successful, false otherwise.
     */
    public boolean addUser(String fullName, String email, String mobile, String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COLUMN_FULLNAME, fullName);
        contentValues.put(COLUMN_EMAIL, email);
        contentValues.put(COLUMN_MOBILE, mobile);
        contentValues.put(COLUMN_USERNAME, username);
        contentValues.put(COLUMN_PASSWORD, hashPassword(password));

        long result = -1;
        try {
            result = db.insertOrThrow(TABLE_USERS, null, contentValues);
        } catch (Exception e) {
            Log.e("DBHelper", "Error inserting user: " + e.getMessage());
        } finally {
            db.close();
        }
        return result != -1;
    }

    /**
     * Validates user login by checking username/email and hashed password.
     * @param usernameOrEmail Username or email input.
     * @param password Plain text password input.
     * @return true if user exists and password matches.
     */
    public boolean validateUser(String usernameOrEmail, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        boolean isValid = false;
        String hashedPassword = hashPassword(password);

        try {
            cursor = db.query(
                    TABLE_USERS,
                    new String[]{COLUMN_ID},
                    "(" + COLUMN_USERNAME + "=? OR " + COLUMN_EMAIL + "=?) AND " + COLUMN_PASSWORD + "=?",
                    new String[]{usernameOrEmail, usernameOrEmail, hashedPassword},
                    null, null, null
            );
            isValid = (cursor != null && cursor.moveToFirst());
        } catch (Exception e) {
            Log.e("DBHelper", "Error validating user: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return isValid;
    }

    /**
     * Retrieves user details by username or email.
     * Caller must close the returned Cursor when done.
     * @param usernameOrEmail The username or email of the user.
     * @return Cursor with user details or null.
     */
    public Cursor getUserDetails(String usernameOrEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            if (usernameOrEmail.contains("@")) {
                cursor = db.query(
                        TABLE_USERS,
                        null,
                        COLUMN_EMAIL + " = ?",
                        new String[]{usernameOrEmail},
                        null, null, null);
            } else {
                cursor = db.query(
                        TABLE_USERS,
                        null,
                        COLUMN_USERNAME + " = ?",
                        new String[]{usernameOrEmail},
                        null, null, null);
            }
        } catch (Exception e) {
            Log.e("DBHelper", "Error getting user details: " + e.getMessage());
        }
        return cursor;
    }

    /**
     * Updates user data.
     * @param oldUsernameOrEmail The current username or email to identify the user.
     * @param newFullName New full name.
     * @param newEmail New email.
     * @param newMobile New mobile.
     * @param newUsername New username.
     * @param newPassword New password (plain text).
     * @return true if update was successful.
     */
    public boolean updateUser(String oldUsernameOrEmail, String newFullName, String newEmail, String newMobile, String newUsername, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COLUMN_FULLNAME, newFullName);
        contentValues.put(COLUMN_EMAIL, newEmail);
        contentValues.put(COLUMN_MOBILE, newMobile);
        contentValues.put(COLUMN_USERNAME, newUsername);
        contentValues.put(COLUMN_PASSWORD, hashPassword(newPassword));

        int result = 0;
        try {
            result = db.update(
                    TABLE_USERS,
                    contentValues,
                    COLUMN_USERNAME + "=? OR " + COLUMN_EMAIL + "=?",
                    new String[]{oldUsernameOrEmail, oldUsernameOrEmail});
        } catch (Exception e) {
            Log.e("DBHelper", "Error updating user: " + e.getMessage());
        } finally {
            db.close();
        }
        return result > 0;
    }

    /**
     * Deletes a user by username.
     * @param username The username of the user to delete.
     * @return true if deletion was successful.
     */
    public boolean deleteUser(String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = 0;
        try {
            result = db.delete(TABLE_USERS, COLUMN_USERNAME + " = ?", new String[]{username});
        } catch (Exception e) {
            Log.e("DBHelper", "Error deleting user: " + e.getMessage());
        } finally {
            db.close();
        }
        return result > 0;
    }
}
