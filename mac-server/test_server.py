import unittest
from server import validate,MODEL
class Test(unittest.TestCase):
 def test_valid(self):
  p=validate({"model":MODEL,"messages":[{"role":"system","content":"a"},{"role":"user","content":"b"}],"max_tokens":99999})
  self.assertEqual(p["max_tokens"],300)
 def test_chat(self):
  p=validate({"model":MODEL,"messages":[{"role":"system","content":"a"},{"role":"user","content":"b"}]},True)
  self.assertEqual(p["max_tokens"],1024)
  self.assertNotIn("response_format",p)
 def test_model(self):
  with self.assertRaises(ValueError):validate({"model":"cloud"})
 def test_roles(self):
  with self.assertRaises(ValueError):validate({"model":MODEL,"messages":[{},{}]})
if __name__=="__main__":unittest.main()
