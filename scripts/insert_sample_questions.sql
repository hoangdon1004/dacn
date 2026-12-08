-- ============================================
-- SAMPLE QUESTIONS FOR TOEIC MVP DATABASE
-- ============================================
-- This script inserts 15 sample questions covering:
-- - READING (6 questions)
-- - VOCABULARY (4 questions)
-- - GRAMMAR (5 questions)
-- - LISTENING (3 questions)
--
-- IMPORTANT: Change @admin_id to the actual admin user ID before running
-- ============================================

-- Step 1: Get the admin user ID
-- Change 'admin@example.com' to your actual admin email
SET @admin_id = (SELECT user_id FROM users WHERE email = 'admin@example.com' LIMIT 1);

-- Step 2: Check if admin user exists
SELECT CONCAT('Admin user ID: ', @admin_id) AS status;

-- Step 3: Insert sample questions
-- ============================================
-- READING QUESTIONS
-- ============================================

INSERT INTO questions (content, option_a, option_b, option_c, option_d, correct_option, skill_type, explanation, is_deleted, created_by, created_at)
VALUES (
  'Which of the following best describes the main idea of the passage? Passage: The global market for renewable energy has expanded significantly over the past decade. Solar and wind power have become increasingly cost-competitive with fossil fuels. Major corporations are now investing heavily in renewable energy projects to reduce their carbon footprint.',
  'Renewable energy is more expensive than fossil fuels',
  'Renewable energy has become increasingly competitive and widely adopted',
  'Solar power is the only viable renewable energy source',
  'Governments should ban the use of fossil fuels immediately',
  'B',
  'READING',
  'The passage states that renewable energy has "expanded significantly" and "become increasingly cost-competitive." Option B correctly summarizes this main idea, while the other options either contradict the passage or are too extreme.',
  FALSE,
  @admin_id,
  NOW()
);

INSERT INTO questions (content, option_a, option_b, option_c, option_d, correct_option, skill_type, explanation, is_deleted, created_by, created_at)
VALUES (
  'What is NOT mentioned as a benefit of working from home? Passage: Working from home has become increasingly popular among professionals. Employees benefit from increased flexibility, reduced commute time, and improved work-life balance. Additionally, companies can save on office space and overhead costs. However, some workers find it challenging to maintain focus without direct supervision.',
  'Reduced commute time',
  'Increased flexibility',
  'Higher salary',
  'Improved work-life balance',
  'C',
  'READING',
  'The passage mentions flexibility, reduced commute time, improved work-life balance, and cost savings. Higher salary is never mentioned as a benefit, making it the correct answer.',
  FALSE,
  @admin_id,
  NOW()
);

INSERT INTO questions (content, option_a, option_b, option_c, option_d, correct_option, skill_type, explanation, is_deleted, created_by, created_at)
VALUES (
  'According to the passage, which of the following is a challenge of remote work? Passage: Working from home has become increasingly popular among professionals. Employees benefit from increased flexibility, reduced commute time, and improved work-life balance. Additionally, companies can save on office space and overhead costs. However, some workers find it challenging to maintain focus without direct supervision.',
  'Increased office costs',
  'Difficulty maintaining focus without supervision',
  'Longer commute times',
  'Reduced flexibility',
  'B',
  'READING',
  'The passage explicitly states: "some workers find it challenging to maintain focus without direct supervision." This is identified as a challenge of working from home.',
  FALSE,
  @admin_id,
  NOW()
);

-- ============================================
-- VOCABULARY QUESTIONS
-- ============================================

INSERT INTO questions (content, option_a, option_b, option_c, option_d, correct_option, skill_type, explanation, is_deleted, created_by, created_at)
VALUES (
  'The word "expand" in the context of market growth is closest in meaning to ___.',
  'shrink',
  'grow',
  'stabilize',
  'decline',
  'B',
  'VOCABULARY',
  '"Expand" means to increase in size or scope, which is synonymous with "grow." The other options represent opposite or unrelated meanings.',
  FALSE,
  @admin_id,
  NOW()
);

INSERT INTO questions (content, option_a, option_b, option_c, option_d, correct_option, skill_type, explanation, is_deleted, created_by, created_at)
VALUES (
  'Ms. Johnson''s presentation was so ___ that it received a standing ovation from the audience.',
  'dull',
  'compelling',
  'tedious',
  'monotonous',
  'B',
  'VOCABULARY',
  'The context indicates that the audience gave a standing ovation, which is a positive response. "Compelling" (engaging and interesting) is the only option that logically explains such a positive reaction. The other options describe negative qualities.',
  FALSE,
  @admin_id,
  NOW()
);

INSERT INTO questions (content, option_a, option_b, option_c, option_d, correct_option, skill_type, explanation, is_deleted, created_by, created_at)
VALUES (
  'The term "overhead costs" refers to ___.',
  'employee wages and salaries',
  'indirect expenses necessary to operate a business',
  'costs related to shipping and delivery',
  'expenses for marketing and advertising',
  'B',
  'VOCABULARY',
  'Overhead costs are the indirect expenses required to run a business, such as rent, utilities, and office equipment. In the context of remote work, companies save on these costs when employees work from home, as there is less need for office space and facilities.',
  FALSE,
  @admin_id,
  NOW()
);

INSERT INTO questions (content, option_a, option_b, option_c, option_d, correct_option, skill_type, explanation, is_deleted, created_by, created_at)
VALUES (
  'The CEO''s decision to expand into new markets was ___, resulting in record profits for the company.',
  'controversial',
  'risky',
  'strategic',
  'unexpected',
  'C',
  'VOCABULARY',
  '"Strategic" means carefully planned and well-thought-out. The context shows that the decision led to positive results (record profits), indicating it was a well-planned move. This is the most appropriate answer.',
  FALSE,
  @admin_id,
  NOW()
);

-- ============================================
-- GRAMMAR QUESTIONS
-- ============================================

INSERT INTO questions (content, option_a, option_b, option_c, option_d, correct_option, skill_type, explanation, is_deleted, created_by, created_at)
VALUES (
  'According to the passage, corporations are investing in renewable energy ___ reduce their carbon footprint.',
  'in order to',
  'regardless of',
  'in spite of',
  'as a result of',
  'A',
  'GRAMMAR',
  '"In order to" expresses purpose or intention, which is the correct logical connector. The passage indicates that corporations are investing in renewable energy with the goal of reducing their carbon footprint.',
  FALSE,
  @admin_id,
  NOW()
);

INSERT INTO questions (content, option_a, option_b, option_c, option_d, correct_option, skill_type, explanation, is_deleted, created_by, created_at)
VALUES (
  'The manager ___ aware that the project deadline has been postponed until next month.',
  'isn''t',
  'hasn''t',
  'didn''t',
  'won''t be',
  'A',
  'GRAMMAR',
  'The sentence requires a present tense negative form. "Isn''t" (is not) is the correct form to show the manager''s current state of awareness. The other options use incorrect tense forms.',
  FALSE,
  @admin_id,
  NOW()
);

INSERT INTO questions (content, option_a, option_b, option_c, option_d, correct_option, skill_type, explanation, is_deleted, created_by, created_at)
VALUES (
  'If the company ___ invested in technology earlier, it would have maintained its market position.',
  'has',
  'have',
  'had',
  'having',
  'C',
  'GRAMMAR',
  'This is a third conditional sentence (expressing a past condition contrary to fact). The correct form is "had invested." "Had" is the past perfect auxiliary needed in the conditional clause.',
  FALSE,
  @admin_id,
  NOW()
);

INSERT INTO questions (content, option_a, option_b, option_c, option_d, correct_option, skill_type, explanation, is_deleted, created_by, created_at)
VALUES (
  'The survey showed that employees ___ more satisfied with their jobs after the company ___ flexible work arrangements.',
  'were / introduced',
  'are / introduced',
  'were / has introduced',
  'are / introduces',
  'A',
  'GRAMMAR',
  'Both clauses refer to past events. "Were" (past tense) is correct for the main clause, and "introduced" (simple past) is correct for the subordinate clause showing the sequence of past events.',
  FALSE,
  @admin_id,
  NOW()
);

INSERT INTO questions (content, option_a, option_b, option_c, option_d, correct_option, skill_type, explanation, is_deleted, created_by, created_at)
VALUES (
  'Digital transformation ___ significant changes in how businesses operate, requiring companies to adapt or risk becoming obsolete.',
  'brings',
  'has brought',
  'brought',
  'is bringing',
  'B',
  'GRAMMAR',
  'The present perfect "has brought" is appropriate here because the action started in the past and continues to have relevance in the present. The passage discusses ongoing changes that affect current business practices.',
  FALSE,
  @admin_id,
  NOW()
);

-- ============================================
-- LISTENING QUESTIONS
-- ============================================

INSERT INTO questions (content, option_a, option_b, option_c, option_d, correct_option, skill_type, explanation, is_deleted, created_by, created_at)
VALUES (
  'Listening Exercise: What is the speaker''s main purpose? Audio Transcript: Hello everyone, I wanted to inform you that our annual conference will be held next month. We will have keynote speakers from leading companies in the tech industry. Registration is now open on our website. Please make sure to submit your payment before the deadline to secure your spot.',
  'To announce the cancellation of the conference',
  'To announce the conference and provide registration information',
  'To criticize the tech industry',
  'To ask for donations',
  'B',
  'LISTENING',
  'The speaker announces an upcoming conference and provides practical information about registration, payment deadlines, and how to register. Option B accurately captures the main purpose.',
  FALSE,
  @admin_id,
  NOW()
);

INSERT INTO questions (content, option_a, option_b, option_c, option_d, correct_option, skill_type, explanation, is_deleted, created_by, created_at)
VALUES (
  'Based on the audio, when should participants submit their payment?',
  'After the conference ends',
  'Before the registration deadline',
  'At the venue on the conference day',
  'Whenever they prefer',
  'B',
  'LISTENING',
  'The speaker explicitly states: "Please make sure to submit your payment before the deadline to secure your spot." This indicates that payment must be made before a specific deadline.',
  FALSE,
  @admin_id,
  NOW()
);

INSERT INTO questions (content, option_a, option_b, option_c, option_d, correct_option, skill_type, explanation, is_deleted, created_by, created_at)
VALUES (
  'In the audio, the speaker mentions that keynote speakers will be from ___.',
  'academic institutions',
  'government agencies',
  'leading companies in the tech industry',
  'non-profit organizations',
  'C',
  'LISTENING',
  'The speaker clearly states: "We will have keynote speakers from leading companies in the tech industry." This directly matches option C.',
  FALSE,
  @admin_id,
  NOW()
);

-- ============================================
-- SUMMARY
-- ============================================
SELECT CONCAT('✓ Successfully inserted 15 sample questions into the database!') AS result;
SELECT 
  skill_type,
  COUNT(*) as count
FROM questions
WHERE created_by = @admin_id AND created_at >= DATE_SUB(NOW(), INTERVAL 1 HOUR)
GROUP BY skill_type;
