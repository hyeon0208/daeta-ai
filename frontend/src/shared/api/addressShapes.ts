// Both come from the address a person opened, and go into addresses of the API and into the path of a cookie.
// Anything else could reach another address.
export const isInviteCode = (value: unknown) => typeof value === 'string' && /^[A-Za-z0-9]+$/.test(value)

export const isUuid = (value: unknown) =>
  typeof value === 'string' && /^[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}$/i.test(value)

export const isQuestionId = isUuid
