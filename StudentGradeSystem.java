package JAVA;

import java.util.Iterator;
import java.util.Scanner;

enum Department {
    CSE, ECE, MECH, CIVIL, IT
}

enum CurrentYear {
    FIRST, SECOND, THIRD, PASSED
}

class Stu implements Comparable<Stu> {
	
    String id;
    String name;
    Department dept;
    CurrentYear year;

    Stu(String name, String id, Department dept, CurrentYear year) {
        this.name = name;
        this.id = id;
        this.dept = dept;
        this.year = year;
    }

    @Override
    public int compareTo(Stu other) {
        return this.id.compareTo(other.id); 
    }

    @Override
    public String toString() {
    	return "Name : "+name+"\nId : "+id+"\nDepartment : "+dept+"\nCurrent Year : "+year;
    }
    
    @Override
    public boolean equals(Object other) {
    	Stu s=(Stu) other;
    	return this.id.equalsIgnoreCase(s.id);
    }
}

public class StudentGradeSystem {
    
	public static Treemap<Stu, String> gradeList = new Treemap<>();
	public static Scanner in=new Scanner(System.in);
	public static StudentGradeSystem app=new StudentGradeSystem();
	// public static StudentGradeDB db=new StudentGradeDB();
	
    public static void main(String[] args) {
    	
    	// if(db.loadAllStudents()!=null) {
    	// 	gradeList.putAll(db.loadAllStudents());
    	// }
    	
    	System.out.println("== Welcome to Student Grade Management System ==");
    	startMenu();
    	
    	
    	
    	
    }
    
    
    public static void startMenu() {
    	int choice=-1;
    	
    	do {
    		System.out.println();
    		System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search Student");
            System.out.println("4. Update Student Grade");
            System.out.println("5. Delete Student");
            System.out.println("0. Exit");
            System.out.print("Enter choice : ");
            choice=in.nextInt();
            in.nextLine();
            
            switch(choice) {
            	case 1:
            		app.addStudent();
            		break;
            	case 2:
            		app.viewStudents();
            		break;
            	case 3:
            		app.searchStudent();
            		break;
            	case 4:
            		app.updateStudentGrade();
            		break;
            	case 5:
            		app.deleteStudent();
            		break;
            	case 0:
            		System.out.println("Thanks for visiting");
            		break;
            	default:
            		System.out.println("Enter any valid choice");
            		break;
            }
    	}while(choice!=0);

    }
    public void addStudent() {
    	
    	String name,id,grade;
    	Department dept;
    	CurrentYear year;
    	
    	System.out.println("Enter Student name : ");
    	name=in.nextLine();
    	System.out.println("Enter Student ID : ");
    	id=in.next();
    	in.nextLine();
    	dept=readDepartment();
    	year=readYear();
    	System.out.println("Enter Student Grade : ");
    	grade=in.next().toUpperCase();
    	
    	Stu s=new Stu(name,id,dept,year);
    	
    	gradeList.put(s, grade);
    	// db.insertStudent(s, grade);
    	
    	System.out.println(name+" Grade Added Successfully");
    	
    }
    
    public void viewStudents() {
    	Iterator<Entry<Stu,String>> list=gradeList.Iterator();
    	while(list.hasNext()) {
    		Entry<Stu,String> student=list.next();
    		System.out.println();
    		System.out.println(student.getKey());
    		System.out.print("Grade : "+student.getValue());
    		System.out.println();
    	}
    }
    
    public void searchStudent() {
        System.out.print("Enter ID to search : ");
        String id=in.nextLine();

        Stu s=findStudentById(id);

        if(s==null) {
            System.out.println("Student not found");
            return;
        }

        System.out.println("Student Found\n" + s + "\nGrade: " + gradeList.get(s));
    }
    
    public void updateStudentGrade() {
    	
        System.out.print("Enter ID to update : ");
        String id=in.nextLine();

        Stu s=findStudentById(id);

        if(s==null) {
            System.out.println("Student not found");
            return;
        }

        System.out.print("Enter new grade : ");
        String grade = in.nextLine().toUpperCase();

        gradeList.set(s, grade);
        // db.updateGrade(id, grade);
        
        System.out.println("Grade updated !");
    }
    
    public void deleteStudent() {
    	
        System.out.print("Enter ID to delete : ");
        String id=in.nextLine();

        Stu s=findStudentById(id);

        if(s==null) {
            System.out.println("Student not found.");
            return;
        }

        gradeList.remove(s);
        // db.deleteStudent(id);
       
        System.out.println("Student deleted");
    }



    
    public static Stu findStudentById(String id) {
        for (Stu s : gradeList.keys()) {
            if (s.id.equals(id)) {
                return s;
            }
        }
        return null;
    }

    
    public static Department readDepartment() {
        while (true) {
            System.out.print("Enter Department (CSE/ECE/MECH/CIVIL/IT) : ");
            String dept = in.nextLine().trim().toUpperCase();

            try {
                return Department.valueOf(dept);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid department ! Please try again");
            }
        }
    }
    
    public static CurrentYear readYear() {
        while (true) {
            System.out.print("Enter Current Year (FIRST/SECOND/THIRD/PASSED) : ");
            String dept = in.nextLine().trim().toUpperCase();

            try {
                return CurrentYear.valueOf(dept);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid year ! Please try again.");
            }
        }
    }


}
