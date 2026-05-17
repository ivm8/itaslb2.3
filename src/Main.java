import java.sql.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws SQLException {
        Scanner scan = new Scanner(System.in);
        lab a = new lab();
        a.sozd();
        while(true) {
            System.out.println("Выберите действие");
            System.out.println("1.Заполнить массив");
            System.out.println("2.Вывести массив");
            System.out.println("3.Вывести массив в таблицу");
            System.out.println("4.Вывести таблицу в массив");
            System.out.println("5.Cортировка");
            System.out.println("6.Вывод всех таблиц");
            System.out.println("7.Вывод данных в exel");
            System.out.println("0.Завершение работы");
            int vib = scan.nextInt();
            if (vib == 1) {
                a.create();
            }
            if (vib == 2) {
                a.viv();
            }
            if(vib==3){
                a.zap();
            }
            if(vib ==0){
                break;
            }
            if(vib==4){
                a.otkr();
            }
            if(vib==5){
                a.puz();
            }
            if(vib==6){
                a.tabli();
            }
            if(vib==7){
                a.exel();
            }
        }
    }
}
class mass{
    public String[] mas= new String[35];
}
class lab extends mass{
    Scanner scan = new Scanner(System.in);
    String tablename;
    Statement stat;
    Connection conn;
    void sozd()throws SQLException{
        Scanner scan = new Scanner(System.in);
        String postgresssqlurl = "jdbc:postgresql://localhost:5432/postgres";
        System.out.println("Введите название таблицы");
        tablename = scan.nextLine();
        try {
            conn = DriverManager.getConnection(postgresssqlurl, "postgres", "ae123");
            System.out.println("Подключение прошло успешно");
        } catch (SQLException e) {
            System.out.println("Не удалось подключится к базе данных");
            System.out.println(e);
        }
        if (conn == null) {
            System.out.println("Нет подключения к БД");
        }
        stat = conn.createStatement();
    }
    void create(){
        for(int i=0;i<35;i++){
            System.out.println("Введите элемент"+(i+1));
            mas[i]=scan.nextLine();
        }
    }
    void viv(){
        for(int i=0;i<35;i++){
            System.out.println(mas[i]);
        }
    }
    void zap()throws SQLException{
        String createTableSQL = "CREATE TABLE IF NOT EXISTS " + tablename + " (" +
                "tt1 VARCHAR(100))";
        stat.executeUpdate(createTableSQL);
        System.out.println("Таблица '" + tablename + "' создана");
        String clearTableSQL = "DELETE FROM " + tablename;
        stat.executeUpdate(clearTableSQL);
        String insertSQL = "INSERT INTO " + tablename + " (tt1) VALUES (?)";
        PreparedStatement pstmt = conn.prepareStatement(insertSQL);

        for (int i = 0; i < 35; i++) {
            String tt1 = mas[i];

            pstmt.setString(1, tt1);
            pstmt.executeUpdate();
        }

        System.out.println("\nТаблица заполнена 35 строками данных!");
        pstmt.close();
    }
    void otkr()throws SQLException{
        if (stat == null) {
            throw new SQLException("Statement не инициализирован");
        }
        String selectSQL = "SELECT tt1 FROM " + tablename;
        ResultSet rs = stat.executeQuery(selectSQL);

        int rowIndex = 0;
        while (rs.next() && rowIndex < 35) {
            mas[rowIndex] = rs.getString("tt1");
            rowIndex++;
        }
        if (rowIndex == 0) {
            System.out.println("Таблица пуста! Ни одной строки не загружено.");
        } else if (rowIndex < 35) {
            System.out.println("Предупреждение: Загружено только " + rowIndex + " строк из 35");
        } else {
            System.out.println("Успешно загружено 35 строк из таблицы в массив");
        }

        rs.close();
    }
    void puz(){
        if (mas == null || mas.length == 0) {
            return;
        }
        int n =35;
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                if (mas[j].compareTo(mas[j + 1]) > 0) {
                    String temp = mas[j];
                    mas[j] = mas[j + 1];
                    mas[j + 1] = temp;
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
    }
    void tabli() throws SQLException {
        if (stat == null) {
            throw new SQLException("Statement не инициализирован");
        }

        String query = "SELECT table_name " +
                "FROM information_schema.tables " +
                "WHERE table_schema = 'public' " +
                "AND table_type = 'BASE TABLE' " +
                "ORDER BY table_name";

        ResultSet rs = stat.executeQuery(query);

        System.out.println("\n=== Список всех таблиц в базе данных ===");
        int count = 0;
        while (rs.next()) {
            count++;
            String tableName = rs.getString("table_name");
            System.out.println(count + ". " + tableName);
        }

        if (count == 0) {
            System.out.println("Таблиц в базе данных не найдено");
        } else {
            System.out.println("Всего таблиц: " + count);
        }

        rs.close();
    }
    void exel() throws SQLException {
        if (stat == null) {
            throw new SQLException("Statement не инициализирован");
        }
        String selectSQL = "SELECT tt1 FROM " + tablename;
        ResultSet rs = stat.executeQuery(selectSQL);
        String filePath = System.getProperty("user.home") + "/Desktop/table_" + tablename + ".csv";

        try (java.io.FileWriter writer = new java.io.FileWriter(filePath, false)) {
            int rowNum = 1;
            while (rs.next()) {
                String value = rs.getString("tt1");
                if (value == null) value = "";

                writer.write(value+"\n");
                rowNum++;
            }

            System.out.println("\n Таблица '" + tablename + "' успешно экспортирована в Excel!");
            System.out.println(" Файл сохранен: " + filePath);
            System.out.println(" Экспортировано строк: " + (rowNum - 1));
            System.out.println(" Откройте файл в Excel (разделитель - точка с запятой)");

        } catch (java.io.IOException e) {
            System.out.println(" Ошибка при создании файла: " + e.getMessage());
        } finally {
            rs.close();
        }
    }
}