package org.example.ai.chat.rag;

import java.security.Provider.Service;

public class Stack {

    public static void main(String[] args) {
        System.err.println( A.value);
    }

    private static void loop(){
        String s;
        for(int i=0;i<10000000L;i++){
            s = String.valueOf(i);
            System.out.println(s);
            loop();
        }
    }

    private static class B{
        static int value =100;
        static {
            System.out.println("class B is initialized");
        }
    }

    class A extends B{
        static {
            System.out.println("class A is initialized");
        }
    }

}
