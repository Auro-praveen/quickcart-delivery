package com.quickcart.user;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Test {

	class Student {
		String name;
		Long id;

		Student(String name, Long id) {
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

		System.err.println((x == y) + "  for ab " + (a == b));

		System.err.println((x.compareTo(y)) + "  compare to " + (a.compareTo(x)));

		int res = Integer.compare(60, 50);

		System.out.println(" - - - " + res);

//		new Test().checkOccurency(builder.toString());
//
//		new Test().checkFinancialTransaction();
		
		Test test = new Test();
		
		test.handleNewProblem();
	}

	boolean checkOccurency(String val) {

		String name = "abasasc";
		boolean result = "abc".chars().allMatch(ch -> name.indexOf(ch) > -1);

		System.out.println(result + " " + val);
		return false;
	}

	public void checkFinancialTransaction() {
		System.out.println(" start storing the values from here ");

		Scanner scan = new Scanner(System.in);

//		int n = scan.nextInt();
		int n = 6;

		Map<String, List<Entry>> map = new HashMap<>();
		
		List<Entry> list = new ArrayList<Entry>();
		
		Entry entry1 = new Entry("TX3001", "A", -100, 10);
		Entry entry2 = new Entry("TX3001", "B", 100, 20);
		Entry entry3 = new Entry("TX3002", "A", -200, 50);
		Entry entry4 = new Entry("TX3002", "A", 200, 56);
		Entry entry5 = new Entry("TX3003", "X", -500, 200);
		Entry entry6 = new Entry("TX3003", "Y", 500, 240);
		
		list.add(entry1);
		list.add(entry2);
		list.add(entry3);
		list.add(entry4);
		list.add(entry5);
		list.add(entry6);
		

		for (int i = 0; i < n; i++) {
//			String trans_id = scan.next();
//			String account_id = scan.next();
//			int amount = scan.nextInt();
//			int timeStamp = scan.nextInt();
//
//			map.computeIfAbsent(trans_id, k -> new ArrayList<>())
//					.add(new Entry(trans_id, account_id, amount, timeStamp));
			
			Entry entry = list.get(i);

			map.computeIfAbsent(entry.trans_id, k -> new ArrayList<>())
					.add(entry);
		}
		
		System.out.println("count : "+ map.size());
		
		String result = calculateTransaction(map);

		System.out.println(result);

	}

	public String calculateTransaction(Map<String, List<Entry>> map) {

		int valid = 0;
		int invalid = 0;
		
		if (map.size() == 0) {
			return invalid + " " + valid;
		}
		
		for (List<Entry> entry : map.values()) {
			
			if (entry.size() == 2) {
				
				
				
				Entry entryA = entry.get(0);
				Entry entryB = entry.get(1);
				
				System.out.println(" here within "+ entryA.trans_id);
				
				if (!entryA.account_id.equals(entryB.account_id)
						&& entryA.amount < 0
						&& entryA.amount + entryB.amount == 0  
						&& entryB.timeStamp - entryA.timeStamp <= 30) {
					System.err.println("nothing here");
					valid ++;
				} else {
					invalid += 2;
				}
				
				
			
				
			} else {
				invalid += entry.size();
			}
			

			
		}

		return invalid + " " + valid;
	}
	
	public void handleNewProblem() {
		
		System.out.println("here within adding handle new problemsss---");
		
		Scanner scan = new Scanner(System.in);
		String[] str = scan.nextLine().split(" ");
		
		int n = Integer.parseInt(scan.nextLine());
		
		List<Integer> arrList = new ArrayList<Integer>();
		
		for(int i = 0; i<str.length; i++) {
			arrList.add(Integer.parseInt(str[i]));
		}
		
		int result = calculateSum(arrList, n);
		System.out.println(result);
	}
	
	
	public int calculateSum(List<Integer> list, int sum) {
		int totalPairs = 0;
		
		if (list.size() == 0) {
			return totalPairs;
		}
		
		for(int i = 0; i < list.size(); i++) {
			for(int j = 0; j < list.size(); j++) {
				if ((list.get(i) + list.get(j) == sum)) {
					totalPairs ++;
					
					System.out.println(list.get(i) + " " + list.get(j));
				}
			}
		}
		
		return totalPairs;
	}
}

class Entry {
	String trans_id;
	String account_id;
	int amount;
	int timeStamp;

	public Entry(String trans_id, String account_id, int amount, int timeStamp) {
		this.trans_id = trans_id;
		this.account_id = account_id;
		this.amount = amount;
		this.timeStamp = timeStamp;
	}
}
