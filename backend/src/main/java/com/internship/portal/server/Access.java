package com.internship.portal.server;

/** Who is allowed to call an API route. */
public enum Access {
    PUBLIC,   // anyone
    ANY_USER, // any logged-in user
    STUDENT,
    COMPANY,
    ADMIN
}
