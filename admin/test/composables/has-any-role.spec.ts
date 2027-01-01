import { describe, expect, test } from "vitest";

import { hasAnyRole } from "@/composables/useHasAnyRole";
import { Role, STAFF_ROLES } from "@/types/Role";

describe("hasAnyRole", () => {
  test("givenStaffRoles_thenAllowEditor", () => {
    expect(hasAnyRole([...STAFF_ROLES], [Role.EDITOR])).toBe(true);
  });

  test("givenStaffRoles_thenRejectReader", () => {
    expect(hasAnyRole([...STAFF_ROLES], [Role.READER])).toBe(false);
  });
});
