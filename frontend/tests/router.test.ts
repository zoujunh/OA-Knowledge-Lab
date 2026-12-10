import { describe, expect, it } from 'vitest';
import { routes } from '../src/router';

describe('Lab Router', () => {
  it('defines overview, diagnostics, 4 unopened module placeholders, and 404 fallback', () => {
    const paths = routes.map((r) => r.path);
    expect(paths).toContain('/');
    expect(paths).toContain('/raw');
    expect(paths).toContain('/wiki');
    expect(paths).toContain('/retrieval');
    expect(paths).toContain('/experiments');
    expect(paths).toContain('/diagnostics');
    expect(paths).toContain('/:pathMatch(.*)*');
  });
});
