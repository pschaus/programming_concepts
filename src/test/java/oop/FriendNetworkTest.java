package oop;

import org.javagrader.Grade;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.ArrayList;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@Grade
class FriendNetworkTest {

    // Small helper method to test whether a list of person numbers
    // contains a certain person. Slow and simple :)
    private static boolean isInList(List<Integer> list, int person) {
        for (int p : list) {
            if (p == person) {
                return true;
            }
        }
        return false;
    }

    @Test
    @Grade(value = 0.5, cpuTimeout = 1)
    public void testConstructorNoInitialFriendships() {
        FriendNetwork network = new FriendNetwork(5);

        // A new friend network is completely empty
        for (int i = 0; i < 5; i++) {
            assertEquals(0, network.getNumberOfFriends(i));
            for (int j = 0; j < 5; j++) {
                if (i != j) {
                    assertFalse(network.areFriends(i, j));
                }
            }
        }
    }

    @Test
    @Grade(value = 0.5, cpuTimeout = 1)
    public void testAddFriendshipIsSymmetric() {
        FriendNetwork network = new FriendNetwork(4);

        network.addFriendship(0, 1);

        // If person 0 is friend of person 1, person 1 is also friend of person 0:
        assertTrue(network.areFriends(0, 1));
        assertTrue(network.areFriends(1, 0));

        // Not friend of yourself
        assertFalse(network.areFriends(0, 0));
        assertFalse(network.areFriends(1, 1));

        // Unrelated pairs must remain unaffected
        assertFalse(network.areFriends(0, 2));
        assertFalse(network.areFriends(0, 3));
        assertFalse(network.areFriends(1, 2));
        assertFalse(network.areFriends(1, 3));
        assertFalse(network.areFriends(2, 3));
    }

    @Test
    @Grade(value = 0.5, cpuTimeout = 1)
    public void testAddFriendshipCalledTwiceHasNoExtraEffect() {
        FriendNetwork network = new FriendNetwork(3);

        network.addFriendship(0, 1);

        // Adding an existing friendship doesn't change anything
        network.addFriendship(0, 1);
        network.addFriendship(1, 0);

        assertTrue(network.areFriends(0, 1));
        assertFalse(network.areFriends(0, 0));
        assertFalse(network.areFriends(1, 1));

        assertEquals(1, network.getNumberOfFriends(0));
        assertEquals(1, network.getNumberOfFriends(1));
    }

    @Test
    @Grade(value = 0.5, cpuTimeout = 1)
    public void testGetNumberOfFriends() {
        // Network from the class comment: friendships 0-1, 0-2, 1-2, 3-4
        FriendNetwork network = new FriendNetwork(5);
        network.addFriendship(0, 1);
        network.addFriendship(0, 2);
        network.addFriendship(1, 2);
        network.addFriendship(3, 4);

        // Person 0 has 2 friends, person 1 has 2 friends, etc.
        assertEquals(2, network.getNumberOfFriends(0));
        assertEquals(2, network.getNumberOfFriends(1));
        assertEquals(2, network.getNumberOfFriends(2));
        assertEquals(1, network.getNumberOfFriends(3));
        assertEquals(1, network.getNumberOfFriends(4));
    }

    @Test
    @Grade(value = 0.5, cpuTimeout = 1)
    public void testGetNumberOfFriendsWithIsolatedPerson() {
        FriendNetwork network = new FriendNetwork(4);
        network.addFriendship(0, 1);
        network.addFriendship(0, 2);

        // Person 3 has no friends at all
        assertEquals(0, network.getNumberOfFriends(3));
        assertEquals(2, network.getNumberOfFriends(0));
    }

    @Test
    @Grade(value = 0.5, cpuTimeout = 1)
    public void testGetMostPopularPeopleBasicExample() {
        // Network from the class comment:
        // friendships 0-1, 0-2, 1-2, 3-4
        FriendNetwork network = new FriendNetwork(5);
        network.addFriendship(0, 1);
        network.addFriendship(0, 2);
        network.addFriendship(1, 2);
        network.addFriendship(3, 4);

        // Persons 0, 1 and 2 each have 2 friends, which is the largest
        // number of friends found in this network
        List<Integer> mostPopular = network.getMostPopularPeople();
        assertEquals(3, mostPopular.size());
        assertTrue(isInList(mostPopular, 0));
        assertTrue(isInList(mostPopular, 1));
        assertTrue(isInList(mostPopular, 2));
    }

    @Test
    @Grade(value = 0.5, cpuTimeout = 1)
    public void testGetMostPopularPeopleWhenEverybodyIsTied() {
        // Nobody has any friend at all, so everybody is tied at 0 friends
        FriendNetwork network = new FriendNetwork(4);

        List<Integer> mostPopular = network.getMostPopularPeople();
        assertEquals(4, mostPopular.size());
        assertTrue(isInList(mostPopular, 0));
        assertTrue(isInList(mostPopular, 1));
        assertTrue(isInList(mostPopular, 2));
        assertTrue(isInList(mostPopular, 3));
    }

    @Test
    @Grade(value = 0.5, cpuTimeout = 1)
    public void testGetCommonFriendsBasicExample() {
        // Network from the class comment:
        // friendships 0-1, 0-2, 1-2, 3-4
        FriendNetwork network = new FriendNetwork(5);
        network.addFriendship(0, 1);
        network.addFriendship(0, 2);
        network.addFriendship(1, 2);
        network.addFriendship(3, 4);

        List<Integer> commonOf1And2 = network.getCommonFriends(1, 2);
        assertEquals(1, commonOf1And2.size());
        assertTrue(isInList(commonOf1And2, 0));

        List<Integer> commonOf0And1 = network.getCommonFriends(0, 1);
        assertEquals(1, commonOf0And1.size());
        assertTrue(isInList(commonOf0And1, 2));

        List<Integer> commonOf0And2 = network.getCommonFriends(0, 2);
        assertEquals(1, commonOf0And2.size());
        assertTrue(isInList(commonOf0And2, 1));
    }

    @Test
    @Grade(value = 0.5, cpuTimeout = 1)
    public void testGetCommonFriendsWhenNoneExist() {
        // Network from the class comment:
        // friendships 0-1, 0-2, 1-2, 3-4
        FriendNetwork network = new FriendNetwork(5);
        network.addFriendship(0, 1);
        network.addFriendship(0, 2);
        network.addFriendship(1, 2);
        network.addFriendship(3, 4);

        // 3 and 4 are direct friends of each other, but share no common friend
        List<Integer> commonOf3And4 = network.getCommonFriends(3, 4);
        assertEquals(0, commonOf3And4.size());

        // 0 and 3 are not related at all
        List<Integer> commonOf0And3 = network.getCommonFriends(0, 3);
        assertEquals(0, commonOf0And3.size());
    }

    @Test
    @Grade(value = 0.5, cpuTimeout = 1)
    public void testGetCommonFriendsWithSeveralCommonFriends() {
        // Person 0 and person 4 are each friends with 1, 2 and 3,
        // and 0 and 4 are also directly friends with each other.
        FriendNetwork network = new FriendNetwork(6);
        network.addFriendship(0, 1);
        network.addFriendship(0, 2);
        network.addFriendship(0, 3);
        network.addFriendship(4, 1);
        network.addFriendship(4, 2);
        network.addFriendship(4, 3);
        network.addFriendship(0, 4);

        // Person 0 and 4 have three common friends
        List<Integer> commonOf0And4 = network.getCommonFriends(0, 4);
        assertEquals(3, commonOf0And4.size());
        assertTrue(isInList(commonOf0And4, 1));
        assertTrue(isInList(commonOf0And4, 2));
        assertTrue(isInList(commonOf0And4, 3));

        // Even though 0 and 4 are friends with each other, neither
        // must appear in each other's common-friends list
        assertFalse(isInList(commonOf0And4, 0));
        assertFalse(isInList(commonOf0And4, 4));

        // Person 5 is unrelated to everybody
        assertEquals(0, network.getNumberOfFriends(5));
    }

    // Small helper class and method to generate a random network together
    // with an independent reference matrix of who is friends with whom.
    private static class RandomNetwork {
        FriendNetwork network;
        boolean[][] expectedFriends;
    }

    private static RandomNetwork buildRandomNetwork(long seed, int n, double friendshipProbability) {
        Random random = new Random(seed);
        RandomNetwork result = new RandomNetwork();
        result.network = new FriendNetwork(n);
        result.expectedFriends = new boolean[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (random.nextDouble() < friendshipProbability) {
                    result.network.addFriendship(i, j);
                    result.expectedFriends[i][j] = true;
                    result.expectedFriends[j][i] = true;
                }
            }
        }
        return result;
    }

    @Test
    @Grade(value = 0.5, cpuTimeout = 1)
    public void testAreFriendsRandomNetwork() {
        int n = 30;
        RandomNetwork r = buildRandomNetwork(42, n, 0.15);

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    assertEquals(r.expectedFriends[i][j], r.network.areFriends(i, j),
                            "areFriends(" + i + ", " + j + ") is wrong");
                }
            }
        }
    }

    @Test
    @Grade(value = 0.5, cpuTimeout = 1)
    public void testGetNumberOfFriendsRandomNetwork() {
        int n = 30;
        RandomNetwork r = buildRandomNetwork(123, n, 0.15);

        for (int person = 0; person < n; person++) {
            int expectedCount = 0;
            for (int j = 0; j < n; j++) {
                if (r.expectedFriends[person][j]) {
                    expectedCount++;
                }
            }
            assertEquals(expectedCount, r.network.getNumberOfFriends(person),
                    "getNumberOfFriends(" + person + ") is wrong");
        }
    }

    @Test
    @Grade(value = 0.5, cpuTimeout = 2)
    public void testGetCommonFriendsRandomNetwork() {
        int n = 30;
        RandomNetwork r = buildRandomNetwork(42, n, 0.15);

        // Check getCommonFriends for every pair of people in the network
        for (int person1 = 0; person1 < n; person1++) {
            for (int person2 = person1 + 1; person2 < n; person2++) {
                List<Integer> expectedCommon = new ArrayList<>();
                for (int candidate = 0; candidate < n; candidate++) {
                    if (candidate != person1 && candidate != person2
                            && r.expectedFriends[person1][candidate]
                            && r.expectedFriends[person2][candidate]) {
                        expectedCommon.add(candidate);
                    }
                }

                List<Integer> actualCommon = r.network.getCommonFriends(person1, person2);

                assertEquals(expectedCommon.size(), actualCommon.size(),
                        "Wrong number of common friends for persons "
                                + person1 + " and " + person2);
                for (int expected : expectedCommon) {
                    assertTrue(isInList(actualCommon, expected),
                            "Missing common friend " + expected + " for persons "
                                    + person1 + " and " + person2);
                }
            }
        }
    }

    @Test
    @Grade(value = 0.5, cpuTimeout = 1)
    public void testGetMostPopularPeopleRandomNetwork() {
        int n = 30;
        RandomNetwork r = buildRandomNetwork(7, n, 0.15);

        int expectedMax = -1;
        List<Integer> expectedMostPopular = new ArrayList<>();
        for (int person = 0; person < n; person++) {
            int count = 0;
            for (int j = 0; j < n; j++) {
                if (r.expectedFriends[person][j]) {
                    count++;
                }
            }
            if (count > expectedMax) {
                expectedMax = count;
                expectedMostPopular.clear();
                expectedMostPopular.add(person);
            } else if (count == expectedMax) {
                expectedMostPopular.add(person);
            }
        }

        List<Integer> actualMostPopular = r.network.getMostPopularPeople();

        assertEquals(expectedMostPopular.size(), actualMostPopular.size(),
                "Wrong number of most popular people");
        for (int expected : expectedMostPopular) {
            assertTrue(isInList(actualMostPopular, expected),
                    "Missing most popular person " + expected);
        }
    }
}