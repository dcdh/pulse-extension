package com.damdamdeo.pulse.extension.core.executedby;

import com.damdamdeo.pulse.extension.core.connecteduser.Username;
import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import com.damdamdeo.pulse.extension.core.job.JobName;

import java.util.Objects;

public sealed interface ExecutedBy
        permits ExecutedBy.Anonymous, ExecutedBy.EndUser, ExecutedBy.ServiceAccount, ExecutedBy.NotAvailable,
        ExecutedBy.Banned, ExecutedBy.Undecodable, ExecutedBy.Job {

    String SEPARATOR = ":";

    ExecutedByEncoded encode(UsernameEncoder usernameEncoder, OwnedBy ownedBy) throws UnableToEncodeException;

    ExecutedByHashed hash(UsernameHasher usernameHasher);

    String value();

    Username username();

    boolean isEndUser();

    boolean isAnonymous();

    record Anonymous() implements ExecutedBy {

        public static final String DISCRIMINANT = "A";

        public static final Anonymous INSTANCE = new Anonymous();

        @Override
        public ExecutedByEncoded encode(final UsernameEncoder usernameEncoder, final OwnedBy ownedBy) {
            return new ExecutedByEncoded(DISCRIMINANT, ownedBy);
        }

        @Override
        public ExecutedByHashed hash(final UsernameHasher usernameHasher) {
            return new ExecutedByHashed(DISCRIMINANT);
        }

        @Override
        public String value() {
            return DISCRIMINANT;
        }

        @Override
        public Username username() {
            throw new UnsupportedOperationException("Anonymous does not have a username");
        }

        @Override
        public boolean isEndUser() {
            return false;
        }

        @Override
        public boolean isAnonymous() {
            return true;
        }
    }

    record EndUser(Username username) implements ExecutedBy {

        public static final String DISCRIMINANT = "EU";

        public EndUser {
            Objects.requireNonNull(username);
        }

        @Override
        public ExecutedByEncoded encode(final UsernameEncoder usernameEncoder, final OwnedBy ownedBy) throws UnableToEncodeException {
            return new ExecutedByEncoded(DISCRIMINANT + SEPARATOR + usernameEncoder.encode(username(), ownedBy).encoded(),
                    ownedBy);
        }

        @Override
        public ExecutedByHashed hash(final UsernameHasher usernameHasher) {
            return new ExecutedByHashed(DISCRIMINANT + SEPARATOR + usernameHasher.hash(username()).hashed());
        }

        @Override
        public String value() {
            return DISCRIMINANT + SEPARATOR + username.username();
        }

        @Override
        public boolean isEndUser() {
            return true;
        }

        @Override
        public boolean isAnonymous() {
            return false;
        }
    }

    record ServiceAccount(String by) implements ExecutedBy {

        public static final String DISCRIMINANT = "SA";

        public ServiceAccount {
            Objects.requireNonNull(by);
            if (by.isBlank()) {
                throw new IllegalArgumentException("by must not be blank");
            }
        }

        @Override
        public ExecutedByEncoded encode(final UsernameEncoder usernameEncoder, final OwnedBy ownedBy) throws UnableToEncodeException {
            return new ExecutedByEncoded(DISCRIMINANT + SEPARATOR + by, ownedBy);
        }

        @Override
        public ExecutedByHashed hash(final UsernameHasher usernameHasher) {
            return new ExecutedByHashed(DISCRIMINANT + SEPARATOR + by);
        }

        @Override
        public String value() {
            return DISCRIMINANT + SEPARATOR + by;
        }

        @Override
        public Username username() {
            throw new UnsupportedOperationException("Service account does not have a username");
        }

        @Override
        public boolean isEndUser() {
            return false;
        }

        @Override
        public boolean isAnonymous() {
            return false;
        }
    }

    record Job(JobName jobName) implements ExecutedBy {

        public static final String DISCRIMINANT = "JOB";

        public Job {
            Objects.requireNonNull(jobName);
        }

        @Override
        public ExecutedByEncoded encode(final UsernameEncoder usernameEncoder, final OwnedBy ownedBy) throws UnableToEncodeException {
            return new ExecutedByEncoded(DISCRIMINANT + SEPARATOR + jobName.name(), ownedBy);
        }

        @Override
        public ExecutedByHashed hash(final UsernameHasher usernameHasher) {
            return new ExecutedByHashed(DISCRIMINANT + SEPARATOR + jobName.name());
        }

        @Override
        public String value() {
            return DISCRIMINANT + SEPARATOR + jobName.name();
        }

        @Override
        public Username username() {
            throw new UnsupportedOperationException("Service account does not have a username");
        }

        @Override
        public boolean isEndUser() {
            return false;
        }

        @Override
        public boolean isAnonymous() {
            return false;
        }
    }

    record NotAvailable() implements ExecutedBy {

        public static final String DISCRIMINANT = "NA";

        public static final NotAvailable INSTANCE = new NotAvailable();

        @Override
        public ExecutedByEncoded encode(final UsernameEncoder usernameEncoder, final OwnedBy ownedBy) throws UnableToEncodeException {
            return new ExecutedByEncoded(DISCRIMINANT, ownedBy);
        }

        @Override
        public ExecutedByHashed hash(final UsernameHasher usernameHasher) {
            return new ExecutedByHashed(DISCRIMINANT);
        }

        @Override
        public String value() {
            return DISCRIMINANT;
        }

        @Override
        public Username username() {
            throw new UnsupportedOperationException("Not available does not have a username");
        }

        @Override
        public boolean isEndUser() {
            return false;
        }

        @Override
        public boolean isAnonymous() {
            return false;
        }
    }

    record Banned() implements ExecutedBy {

        public static final String DISCRIMINANT = "BANNED";

        public static final Banned INSTANCE = new Banned();

        @Override
        public ExecutedByEncoded encode(final UsernameEncoder usernameEncoder, final OwnedBy ownedBy) throws UnableToEncodeException {
            throw new UnsupportedOperationException("Banned does not have an encoded value");
        }

        @Override
        public ExecutedByHashed hash(final UsernameHasher usernameHasher) {
            throw new UnsupportedOperationException("Banned does not have a hash");
        }

        @Override
        public String value() {
            return DISCRIMINANT;
        }

        @Override
        public Username username() {
            throw new UnsupportedOperationException("Banned does not have a username");
        }

        @Override
        public boolean isEndUser() {
            return false;
        }

        @Override
        public boolean isAnonymous() {
            return false;
        }
    }

    record Undecodable() implements ExecutedBy {

        public static final String DISCRIMINANT = "UNDECODABLE";

        public static final Undecodable INSTANCE = new Undecodable();

        @Override
        public ExecutedByEncoded encode(final UsernameEncoder usernameEncoder, final OwnedBy ownedBy) throws UnableToEncodeException {
            throw new UnsupportedOperationException("Banned does not have an encoded value");
        }

        @Override
        public ExecutedByHashed hash(final UsernameHasher usernameHasher) {
            throw new UnsupportedOperationException("Banned does not have a hash");
        }

        @Override
        public String value() {
            return DISCRIMINANT;
        }

        @Override
        public Username username() {
            throw new UnsupportedOperationException("Banned does not have a username");
        }

        @Override
        public boolean isEndUser() {
            return false;
        }

        @Override
        public boolean isAnonymous() {
            return false;
        }
    }
}
