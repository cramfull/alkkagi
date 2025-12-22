package ssafy.project.alkkagi.problem.entity;

import ssafy.project.alkkagi.commons.exception.CustomException;
import ssafy.project.alkkagi.commons.exception.ErrorCode;

public enum PlatformType {
    BOJ,
    PROGRAMMERS,
    SWEA;

    public static PlatformType fromString(String platformType) {
        if (platformType == null || platformType.trim().isEmpty()) {
            throw new CustomException("platformType is Null", ErrorCode.INVALID_PARAMETER);
        }
        try{
            return PlatformType.valueOf(platformType.toUpperCase());
        }catch (IllegalArgumentException e){
            throw new CustomException("platformType is Incorrect", ErrorCode.INVALID_PARAMETER);
        }
    }
}
