-- ===========================================================================
-- V2: Seed reference data (languages, tags) and demo problems.
-- The bootstrap admin user is created programmatically at startup
-- (see AdminBootstrap) so its password is BCrypt-hashed with the app config.
-- ===========================================================================

INSERT INTO languages (name, code, compile_cmd, run_cmd, source_file, time_factor, memory_factor) VALUES
 ('C++17', 'cpp',
  'g++ -O2 -std=gnu++17 -o /box/Main /box/Main.cpp',
  '/box/Main',
  'Main.cpp', 1.0, 1.0),
 ('Java 21', 'java',
  'javac -d /box /box/Main.java',
  'java -Xmx{MEM}m -cp /box Main',
  'Main.java', 2.0, 2.0),
 ('Python 3', 'python',
  NULL,
  'python3 /box/Main.py',
  'Main.py', 3.0, 2.0);

INSERT INTO tags (name, slug) VALUES
 ('Array', 'array'),
 ('String', 'string'),
 ('Hash Table', 'hash-table'),
 ('Math', 'math'),
 ('Dynamic Programming', 'dynamic-programming'),
 ('Greedy', 'greedy'),
 ('Sorting', 'sorting'),
 ('Binary Search', 'binary-search'),
 ('Graph', 'graph'),
 ('Two Pointers', 'two-pointers'),
 ('Implementation', 'implementation'),
 ('Recursion', 'recursion');

-- ---------- Demo problem 1: A + B ----------
INSERT INTO problems (slug, title, statement, input_format, output_format, constraints, explanation,
                      difficulty, time_limit_ms, memory_limit_mb, published)
VALUES ('a-plus-b', 'A + B',
 'Given two integers A and B, compute and print their sum.',
 'A single line containing two space-separated integers A and B.',
 'A single integer: the value of A + B.',
 '-10^9 <= A, B <= 10^9',
 'Read the two integers and output their sum.',
 'EASY', 1000, 256, TRUE);

INSERT INTO problem_samples (problem_id, ordering, input, output, explanation)
VALUES ((SELECT id FROM problems WHERE slug='a-plus-b'), 0, '2 3', '5', '2 + 3 = 5');

INSERT INTO test_cases (problem_id, ordering, input, expected_output, is_sample) VALUES
 ((SELECT id FROM problems WHERE slug='a-plus-b'), 0, '2 3', '5', TRUE),
 ((SELECT id FROM problems WHERE slug='a-plus-b'), 1, '-1000000000 1000000000', '0', FALSE),
 ((SELECT id FROM problems WHERE slug='a-plus-b'), 2, '100 250', '350', FALSE),
 ((SELECT id FROM problems WHERE slug='a-plus-b'), 3, '0 0', '0', FALSE);

INSERT INTO problem_tags (problem_id, tag_id) VALUES
 ((SELECT id FROM problems WHERE slug='a-plus-b'), (SELECT id FROM tags WHERE slug='math')),
 ((SELECT id FROM problems WHERE slug='a-plus-b'), (SELECT id FROM tags WHERE slug='implementation'));

-- ---------- Demo problem 2: Reverse String ----------
INSERT INTO problems (slug, title, statement, input_format, output_format, constraints, explanation,
                      difficulty, time_limit_ms, memory_limit_mb, published)
VALUES ('reverse-string', 'Reverse String',
 'Given a string S, print the string reversed.',
 'A single line containing the string S (no spaces).',
 'The reversed string on a single line.',
 '1 <= |S| <= 10^5',
 'Iterate from the last character to the first.',
 'EASY', 1000, 256, TRUE);

INSERT INTO problem_samples (problem_id, ordering, input, output, explanation)
VALUES ((SELECT id FROM problems WHERE slug='reverse-string'), 0, 'hello', 'olleh', 'hello reversed is olleh');

INSERT INTO test_cases (problem_id, ordering, input, expected_output, is_sample) VALUES
 ((SELECT id FROM problems WHERE slug='reverse-string'), 0, 'hello', 'olleh', TRUE),
 ((SELECT id FROM problems WHERE slug='reverse-string'), 1, 'a', 'a', FALSE),
 ((SELECT id FROM problems WHERE slug='reverse-string'), 2, 'racecar', 'racecar', FALSE),
 ((SELECT id FROM problems WHERE slug='reverse-string'), 3, 'abcdef', 'fedcba', FALSE);

INSERT INTO problem_tags (problem_id, tag_id) VALUES
 ((SELECT id FROM problems WHERE slug='reverse-string'), (SELECT id FROM tags WHERE slug='string')),
 ((SELECT id FROM problems WHERE slug='reverse-string'), (SELECT id FROM tags WHERE slug='two-pointers'));

-- ---------- Demo problem 3: Max Subarray Sum ----------
INSERT INTO problems (slug, title, statement, input_format, output_format, constraints, explanation,
                      difficulty, time_limit_ms, memory_limit_mb, published)
VALUES ('max-subarray-sum', 'Maximum Subarray Sum',
 'Given an array of N integers, find the maximum sum of any contiguous non-empty subarray.',
 'The first line contains N. The second line contains N space-separated integers.',
 'A single integer: the maximum subarray sum.',
 '1 <= N <= 10^5, -10^9 <= a_i <= 10^9',
 'Use Kadane''s algorithm in O(N).',
 'MEDIUM', 2000, 256, TRUE);

INSERT INTO problem_samples (problem_id, ordering, input, output, explanation)
VALUES ((SELECT id FROM problems WHERE slug='max-subarray-sum'), 0,
 '5
-2 1 -3 4 -1', '4', 'The subarray [4] has the maximum sum 4.');

INSERT INTO test_cases (problem_id, ordering, input, expected_output, is_sample) VALUES
 ((SELECT id FROM problems WHERE slug='max-subarray-sum'), 0, '5
-2 1 -3 4 -1', '4', TRUE),
 ((SELECT id FROM problems WHERE slug='max-subarray-sum'), 1, '1
-5', '-5', FALSE),
 ((SELECT id FROM problems WHERE slug='max-subarray-sum'), 2, '4
1 2 3 4', '10', FALSE),
 ((SELECT id FROM problems WHERE slug='max-subarray-sum'), 3, '3
-1 -2 -3', '-1', FALSE);

INSERT INTO problem_tags (problem_id, tag_id) VALUES
 ((SELECT id FROM problems WHERE slug='max-subarray-sum'), (SELECT id FROM tags WHERE slug='array')),
 ((SELECT id FROM problems WHERE slug='max-subarray-sum'), (SELECT id FROM tags WHERE slug='dynamic-programming'));
