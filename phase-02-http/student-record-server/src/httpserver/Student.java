/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author mhmaa
 */
public class Student {
    String id;
    String name;
    String major;

    public Student(String id, String name, String major) {
        this.id = id;
        this.name = name;
        this.major = major;
    }

    public String toJSON() {
        return "{ \"id\": \"" + id + "\", \"name\": \"" + name + "\", \"major\": \"" + major + "\" }";
    }
}