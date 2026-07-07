package com.quickcart.user;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class Test {
	
	
	class Student {
		String name;
		Long id;
		
	   Student(String name, Long id){
			this.name = name;
			this.id = id;
		}
	}

	public static void main(String[] args) throws IOException {

//		BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
//		
//		System.out.println("enter the size of the arr : " );
//		int size = Integer.valueOf(reader.readLine());
//		int[] numbers = new int[size];
//		
//		System.out.println("size is : "+size);
//		
//		System.out.println("Enter "+size+" integer values by space or in next line :");
//		
//		for (int i = 0; i < size; i++) {
//			numbers[i] = Integer.valueOf(reader.readLine());
//		}
//		
//		
//		System.out.println("get the value at the index : ");
//		System.out.println("value is : "+numbers[Integer.valueOf(reader.readLine())]);
//		
//		
//		Map<String, Student> map = new HashMap<String, Student>();
		
		String s = "somename";
		
		StringBuilder builder = new StringBuilder();
		builder.append("something");
		builder.append("ll");
		builder.append(s.charAt(0));
		s += s.charAt(0);
		
		System.out.println(s.substring(0, 2));
		
		System.out.println(Math.min(5, 2));
		
		System.out.println("verifying below :---- ");
		
		Integer x = 100;
		Integer y = 100;
		
		
		Integer a = 200;
		Integer b = 200;
		
		System.err.println((x==y )+ "  for ab " + (a == b));
		
		System.err.println((x.compareTo(y) )+ "  compare to " + (a.compareTo(x)));
		
		int res = Integer.compare(60, 50);
		
		System.out.println(" - - - "+res);
		
		new Test().checkOccurency(builder.toString());
	
		
		
		
	}
		
	boolean checkOccurency(String val) {
		
		String name = "abasasc";
		boolean result = "abc".chars().allMatch(ch -> name.indexOf(ch) > -1);
		
		
		System.out.println(result + " " + val);
		return false;
	}
	
	
}
