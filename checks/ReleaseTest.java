package com.accord.earth;
public class ReleaseTest {
    public static void main(String[] args){
        String hash="a".repeat(64);
        if(!ReleasePolicy.valid(8,"0.8",hash) || !ReleasePolicy.valid(10,"0.10.1",hash)
          || ReleasePolicy.valid(0,"0.9",hash) || ReleasePolicy.valid(9,"../0.9",hash)
          || ReleasePolicy.valid(9,"0.9",hash+"0")) throw new AssertionError();
    }
}
