import Keycloak from 'keycloak-js';

const keycloakConfig = {
    url: import.meta.env.VITE_KEYCLOAK_URL || 'http://localhost:8765/auth',
    realm: import.meta.env.VITE_KEYCLOAK_REALM || 'identity-service',
    clientId: import.meta.env.VITE_KEYCLOAK_CLIENT_ID || 'identity-client',
};

const keycloak = new Keycloak(keycloakConfig);

export default keycloak;
