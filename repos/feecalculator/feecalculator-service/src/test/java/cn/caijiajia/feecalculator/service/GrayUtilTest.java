package cn.caijiajia.feecalculator.service;


import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;


public class GrayUtilTest {

    @Test
    public void prefixGrayByUid_whenGrayUidConfigListIsNull_shouldReturnFalse() {
        // Given
        String uid = "12345";
        List<String> grayUidConfigList = null;

        // When
        boolean result = GrayUtil.prefixGrayByUid(uid, grayUidConfigList);

        // Then
        assertFalse(result);
    }

    @Test
    public void prefixGrayByUid_whenGrayUidConfigListIsEmpty_shouldReturnTrue() {
        // Given
        String uid = "12345";
        List<String> grayUidConfigList = Collections.emptyList();

        // When
        boolean result = GrayUtil.prefixGrayByUid(uid, grayUidConfigList);

        // Then
        assertTrue(result);
    }

    @Test
    public void prefixGrayByUid_whenUidStartsWithConfiguredPrefix_shouldReturnTrue() {
        // Given
        String uid = "12345678";
        List<String> grayUidConfigList = Arrays.asList("123", "456", "789");

        // When
        boolean result = GrayUtil.prefixGrayByUid(uid, grayUidConfigList);

        // Then
        assertTrue(result);
    }

    @Test
    public void prefixGrayByUid_whenUidDoesNotStartWithAnyConfiguredPrefix_shouldReturnFalse() {
        // Given
        String uid = "12345678";
        List<String> grayUidConfigList = Arrays.asList("abc", "4567", "xyz");

        // When
        boolean result = GrayUtil.prefixGrayByUid(uid, grayUidConfigList);

        // Then
        assertFalse(result);
    }

    @Test
    public void prefixGrayByUid_whenMultiplePrefixesAndUidMatchesDifferentOne_shouldReturnTrue() {
        // Given
        String uid = "abcdefg";
        List<String> grayUidConfigList = Arrays.asList("123", "abc", "xyz");

        // When
        boolean result = GrayUtil.prefixGrayByUid(uid, grayUidConfigList);

        // Then
        assertTrue(result);
    }
}