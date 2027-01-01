import type { UserInfo } from "@/types/UserInfo";

import { defaultCatchHandler, getConfig } from "@/apis/fetch-utils";
import { USERINFO_EMPTY } from "@/types/UserInfo";

export class UserInfoAuthError extends Error {
  constructor() {
    super("Authentication has ended.");
    this.name = "UserInfoAuthError";
  }
}

export class UserInfoLoadError extends Error {
  constructor() {
    super("User info could not be loaded.");
    this.name = "UserInfoLoadError";
  }
}

/**
 * Retrieves the user data via the userinfo route of the API gateway. The SSO client must be configured so that
 * that the claims offered by Keycloak (see API definition) are correctly delivered in the protocol mapper.
 * You can check which mappers are set in Keycloak UI or the local development stack files under /stack/keycloak.
 * For testdata you might need to create custom user attributes and mappers manually.
 *
 * API-Definition (internal only): https://wiki.muenchen.de/betriebshandbuch/wiki/Red_Hat_Single_Sign-On_(Keycloak)#Scopes
 */
export function getUserInfo(): Promise<UserInfo> {
  return fetch("/api/sso/userinfo", getConfig())
    .catch((error: Error) =>
      defaultCatchHandler(
        error,
        "Beim Laden der UserInfo ist ein Fehler aufgetreten."
      )
    )
    .then((response) => {
      if (response.type === "opaqueredirect" || response.status === 401) {
        throw new UserInfoAuthError();
      }
      if (!response.ok) {
        throw new UserInfoLoadError();
      }
      return response.json();
    })
    .then((userInfo: Partial<UserInfo>) => {
      return {
        ...USERINFO_EMPTY,
        ...userInfo,
      };
    });
}
