package gym.repository;

import gym.model.Member;

import java.util.List;
import java.util.Optional;

/**
 * Data-layer contract for storing members.
 * The business layer depends on this interface, not on a concrete storage,
 * so file storage can later be replaced by a database without touching services.
 */
public interface MemberRepository {
    List<Member> findAll();

    Optional<Member> findById(int id);

    /** Stores a new member, assigns a fresh id and returns the saved member. */
    Member add(Member member);

    /** Replaces the member with the same id. Returns false if it does not exist. */
    boolean update(Member member);

    /** Removes the member. Returns false if it does not exist. */
    boolean delete(int id);
}
