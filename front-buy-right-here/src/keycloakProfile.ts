import type Keycloak from 'keycloak-js'

export function openKeycloakProfile(keycloak: Keycloak): void {
  const accountUrl = new URL(keycloak.createAccountUrl({ redirectUri: window.location.href }))
  accountUrl.hash = '/personal-info'
  window.location.assign(accountUrl.toString())
}
