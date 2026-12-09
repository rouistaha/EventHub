const jwt = require("jsonwebtoken");
const jwksClient = require("jwks-rsa");

const client = jwksClient({
    jwksUri: process.env.KEYCLOAK_JWKS_URI ||
    "http://localhost:8180/realms/eventhub/protocol/openid-connect/certs",
    cache: true,
    rateLimit: true
});

function getKey(header, callback) {
    client.getSigningKey(header.kid, (err, key) => {
        if (err) {
            return callback(err);
        }

        const signingKey = key.getPublicKey();
        callback(null, signingKey);
    });
}

function authenticateToken(req, res, next) {
    const authHeader = req.headers.authorization;

    if (!authHeader || !authHeader.startsWith("Bearer ")) {
        return res.status(401).json({
            message: "Missing or invalid Authorization header"
        });
    }

    const token = authHeader.split(" ")[1];

    jwt.verify(
        token,
        getKey,
        {
            algorithms: ["RS256"],
            issuer: "http://localhost:8180/realms/eventhub"
        },
        (err, decoded) => {
            if (err) {
                return res.status(401).json({
                    message: "Invalid or expired token",
                    error: err.message
                });
            }

            req.user = decoded;
            next();
        }
    );
}

function requireRoles(...allowedRoles) {
    return (req, res, next) => {
        const userRoles = req.user?.realm_access?.roles || [];

        const hasRole = allowedRoles.some(role =>
            userRoles.includes(role)
        );

        if (!hasRole) {
            return res.status(403).json({
                message: "You do not have permission to access this resource"
            });
        }

        next();
    };
}

module.exports = {
    authenticateToken,
    requireRoles
};