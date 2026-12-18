package com.accord.earth;
final class ReleasePolicy {
    static boolean valid(int code,String version,String hash){
        return code>0 && version.matches("[0-9]{1,5}([.][0-9]{1,5}){1,2}") && hash.matches("[a-f0-9]{64}");
    }
}
