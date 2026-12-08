package oop;

import java.util.List;

// You can add new imports to this file

// BEGIN STRIP
import java.util.ArrayList;
// END STRIP

/**
 * A social network keeps track of friendships between people.
 * There are n people in the network, numbered from 0 to n-1.
 *
 * A friendship is always mutual: if person 3 is a friend of person 5,
 * then person 5 is also a friend of person 3.
 *
 * A person is never friend of himself/herself, i.e. person 3 is not
 * friend of person 3.
 *
 * We can represent the friendships as an n x n matrix.
 * Here is an example with five people where person 0 and 1,
 * person 0 and 2, person 1 and 2, and person 3 and 4 are friends:
 *
 *        0      1      2      3      4
 *   0  false   true   true  false  false
 *   1  true   false   true  false  false
 *   2  true    true  false  false  false
 *   3  false  false  false  false   true
 *   4  false  false  false   true  false
 *
 */


public class FriendNetwork {
    // You can add new methods and fields to this class

    // BEGIN STRIP
    boolean[][] friends;
    // END STRIP

    /**
     * Constructor for a network of "numberOfPeople" people (numbered
     * from 0 to numberOfPeople-1), with no friendships at all initially.
     *
     * You can assume that numberOfPeople is always greater than 0.
     */
    public FriendNetwork(int numberOfPeople) {
        // TODO
        // BEGIN STRIP
        friends = new boolean[numberOfPeople][numberOfPeople];
        // END STRIP
    }

    /**
     * Makes person1 and person2 become friends with each other.
     *
     * You can assume that person1 and person2 are valid person numbers
     * (between 0 and numberOfPeople-1) and that they are different.
     *
     * The method must not do anything if person1 and person2 are
     * already friends.
     */
    public void addFriendship(int person1, int person2) {
        // TODO
        // BEGIN STRIP
        friends[person1][person2] = true;
        friends[person2][person1] = true;
        // END STRIP
    }

    /**
     * Returns whether person1 and person2 are friends.
     *
     * You can assume that person1 and person2 are valid person numbers
     * (between 0 and numberOfPeople-1).
     */
    public boolean areFriends(int person1, int person2) {
        // TODO
        // STUDENT return false;
        // BEGIN STRIP
        return friends[person1][person2];
        // END STRIP
    }

    /**
     * Returns the number of friends that the given person has.
     *
     * You can assume that "person" is a valid person number (between
     * 0 and numberOfPeople-1).
     */
    public int getNumberOfFriends(int person) {
        // TODO
        // STUDENT return -1;
        // BEGIN STRIP
        int count = 0;
        for (int i = 0; i < friends.length; i++) {
            if (friends[person][i]) {
                count++;
            }
        }
        return count;
        // END STRIP
    }

    /**
     * Returns the list of all people who have the largest number of
     * friends in the whole network (there can be several such people).
     *
     * The order of the people in the returned list does not matter.
     * The list must never be empty (in the worst case, every person
     * has zero friends, and the list then contains everybody).
     * The list must never contain the same person twice.
     *
     * You might have a more efficient implementation, but any solution
     * with O(n²) time complexity is acceptable.
     *
     * Example: in the network described in the class comment above,
     * getMostPopularPeople() must return a list containing exactly
     * the persons 0, 1 and 2 (each of them has 2 friends, which is
     * the largest number of friends found in this network).
     */
    public List<Integer> getMostPopularPeople() {
        // TODO
        // STUDENT return null;
        // BEGIN STRIP
        ArrayList<Integer> mostPopular = new ArrayList<>();
        int maxFriends = -1;
        for (int person = 0; person < friends.length; person++) {
            int count = getNumberOfFriends(person);
            if (count > maxFriends) {
                maxFriends = count;
                mostPopular.clear();
                mostPopular.add(person);
            } else if (count == maxFriends) {
                mostPopular.add(person);
            }
        }
        return mostPopular;
        // END STRIP
    }


    /**
     * Returns the list of all "common friends" of person1 and person2,
     * i.e., the people who are friends of both person1 AND person2.
     * Person1 and person2 themselves must never appear in the result,
     * even if they happen to be friends with each other.
     *
     * The order of the people in the returned list does not matter.
     * The list must be empty if person1 and person2 have no common
     * friend. The list must never contain the same person twice.
     *
     * You can assume that person1 and person2 are valid, different
     * person numbers (between 0 and numberOfPeople-1).
     *
     * Example: in the network described in the class comment above,
     * getCommonFriends(1, 2) must return a list containing only
     * person 0 (because person 0 is a friend of both 1 and 2).
     */
    public List<Integer> getCommonFriends(int person1, int person2) {
        // TODO
        // STUDENT return null;
        // BEGIN STRIP
        ArrayList<Integer> commonFriends = new ArrayList<>();
        for (int i = 0; i < friends.length; i++) {
            if (i!=person1 && i!=person2 && friends[person1][i] && friends[person2][i]) {
                commonFriends.add(i);
            }
        }
        return commonFriends;
        // END STRIP
    }

}
