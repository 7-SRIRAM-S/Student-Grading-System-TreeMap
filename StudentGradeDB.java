package JAVA;

import java.sql.*;
import java.util.ArrayList;

public class StudentGradeDB {
	// con c=null
    private static final String DBNAME = "studentgrades";
    private static final String ROOTURL = "jdbc:mysql://localhost:3306/";
    private static final String DBURL = ROOTURL + DBNAME;
    private static final String USER = "root";
    private static final String PASS = "Sri@2005";

    public StudentGradeDB() {
        initializeDatabase();
        initializeTable();
        // con=getcon();
    }


    public Connection getConnection(){
    	Connection con=null;
    	
    	try {
			con=DriverManager.getConnection(DBURL,USER,PASS);
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    	return con;
        
    }

    private void initializeDatabase() {
    	Connection con=null;
        try {
            con = DriverManager.getConnection(ROOTURL, USER, PASS);
            Statement st = con.createStatement();
            String query="create database if not exists "+DBNAME;
            st.executeUpdate(query);
            
        } 
        catch (SQLException e) {
            e.printStackTrace();
        }
        finally {
            try {
				con.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
        }
    }

    private void initializeTable() {
        try {
            Connection con=getConnection();
            Statement st=con.createStatement();

            String query="create table if not exists students(id varchar(20) primary key, name varchar(50), department varchar(20), year varchar(20), grade varchar(5))";
            
            st.executeUpdate(query);
      
            con.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public void insertStudent(Stu s, String grade) {
        try {
            Connection con = getConnection();

            String query = "insert into students values (?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, s.id);
            ps.setString(2, s.name);
            ps.setString(3, s.dept.toString());
            ps.setString(4, s.year.toString());
            ps.setString(5, grade);

            ps.executeUpdate();

            con.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateGrade(String id, String newGrade) {
        try {
            Connection con = getConnection();

            String query = "update students set grade = ? where id = ?";
            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, newGrade);
            ps.setString(2, id);

            ps.executeUpdate();

            con.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteStudent(String id) {
        try {
            Connection con = getConnection();

            String query = "delete from students where id = ?";
            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, id);
            ps.executeUpdate();

            con.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Treemap<Stu,String> loadAllStudents() {
    	Treemap<Stu,String> map = new Treemap<>();
        Stu s=null;
        boolean isEmptySet=true;
        try {
            Connection con = getConnection();
            Statement st = con.createStatement();
            String query="select * from students";
            ResultSet rs = st.executeQuery(query);
            
            while(rs.next()){
            	isEmptySet=false;
                s = new Stu(rs.getString("name"),rs.getString("id"),Department.valueOf(rs.getString("department")),CurrentYear.valueOf(rs.getString("year")));
                String grade = rs.getString("grade");
                map.put(s, grade);
            }
            
            con.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
        if(isEmptySet) {
        	return null;
        }
       
        return map;
    }
}
