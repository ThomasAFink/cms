export enum Role {
  ADMIN = "admin",
  EDITOR = "editor",
  AUTHOR = "author",
  CONTRIBUTOR = "contributor",
  READER = "reader",
}

export const CMS_ROLES = [
  Role.ADMIN,
  Role.EDITOR,
  Role.AUTHOR,
  Role.CONTRIBUTOR,
  Role.READER,
] as const;

export const STAFF_ROLES = [
  Role.ADMIN,
  Role.EDITOR,
  Role.AUTHOR,
  Role.CONTRIBUTOR,
] as const;
