package top.isaac.domain.model;

import java.util.Objects;
import java.util.regex.Pattern;

public class ThreadPoolName{
    private static final Pattern PATTERN =
            Pattern.compile("^[a-zA-Z][a-zA-Z0-9_-]{2,31}$");

    private final String value;

    private ThreadPoolName(String value) {
        this.value = value;
    }

    public static ThreadPoolName of(String name){
        if(name == null){
            throw new IllegalArgumentException("ThreadPoolName cannot be null");
        }
        String normalized = name.trim();
        if(normalized.isEmpty()){
            throw new IllegalArgumentException("ThreadPoolName cannot be empty");
        }
        if(!PATTERN.matcher(normalized).matches()){
            throw new IllegalArgumentException(
                    "Invalid ThreadPoolName: must match " + PATTERN.pattern());
        }
        return new ThreadPoolName(normalized);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if(this == o)return true;
        if(!(o instanceof ThreadPoolName))return false;
        ThreadPoolName that = (ThreadPoolName) o;
        return value.equals(that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}