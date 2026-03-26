import { z } from 'zod';

export const ClassSchema = z.object({
  name: z.string().min(1, 'Class name is required'),
  sections: z.array(z.string())
});

export const ClassDataSchema = z.object({
  name: z.string().min(1, 'Class name is required'),
  sections: z.string()
});

export const ClassTeacherSchema = z.object({
  classId: z.number().min(1, 'Class is required'),
  sectionId: z.number().min(1, 'Section is required'),
  teacherId: z.number().min(1, 'Teacher is required')
});
