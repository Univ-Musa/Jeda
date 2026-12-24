package id.musa.jeda.database;

import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Mengikuti pola DataHelper dari project SqlLitePraktikum:
 * menyalin file database jeda_dzikir.db3 dari folder assets/ ke folder databases aplikasi.
 *
 * Perbaikan dari SqlLitePraktikum agar CRUD berjalan:
 * 1. Path database mengarah ke package aplikasi ini (id.musa.jeda).
 * 2. Dibuka dengan OPEN_READWRITE agar bisa INSERT, UPDATE, DELETE (bukan OPEN_READONLY).
 */
public class DataHelper {

    private final String DB_NAME = "jeda_dzikir.db3";
    private final String DB_PATH = "/data/data/id.musa.jeda/databases/" + DB_NAME;
    private final Context myContext;

    public SQLiteDatabase myDataBase;

    public DataHelper(Context context) {
        this.myContext = context;
    }

    // Salin file assets/jeda_dzikir.db3 ke penyimpanan database aplikasi
    private void copyDataBase() throws IOException {
        File outFile = new File(DB_PATH);
        if (outFile.exists()) {
            return;
        }

        File parentDir = outFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        InputStream mInput = myContext.getAssets().open(DB_NAME);
        OutputStream mOutput = new FileOutputStream(outFile);

        byte[] mBuffer = new byte[1024];
        int mLength;
        while ((mLength = mInput.read(mBuffer)) > 0) {
            mOutput.write(mBuffer, 0, mLength);
        }

        mOutput.flush();
        mOutput.close();
        mInput.close();
    }

    public void createDatabase() throws IOException {
        if (!checkDatabase()) {
            copyDataBase();
        }
    }

    private boolean checkDatabase() {
        SQLiteDatabase checkDB = null;
        try {
            checkDB = SQLiteDatabase.openDatabase(DB_PATH, null, SQLiteDatabase.OPEN_READONLY);
        } catch (SQLiteException e) {
            // File database belum ada
        }
        if (checkDB != null) {
            checkDB.close();
            return true;
        }
        return false;
    }

    // Dibuka mode READWRITE supaya bisa INSERT, UPDATE, DELETE
    public void openDataBase() throws SQLException {
        if (myDataBase == null || !myDataBase.isOpen()) {
            myDataBase = SQLiteDatabase.openDatabase(DB_PATH, null, SQLiteDatabase.OPEN_READWRITE);
        }
    }

    public synchronized void close() {
        if (myDataBase != null && myDataBase.isOpen()) {
            myDataBase.close();
        }
    }

    // Sama seperti qryExec() di SqlLitePraktikum (untuk INSERT / UPDATE / DELETE)
    public void qryExec(String qry, Object[] bindArgs) {
        myDataBase.execSQL(qry, bindArgs);
    }

    // Sama seperti selectTable() di SqlLitePraktikum (untuk SELECT)
    public Cursor selectTable(String qry) {
        return myDataBase.rawQuery(qry, null);
    }
}
