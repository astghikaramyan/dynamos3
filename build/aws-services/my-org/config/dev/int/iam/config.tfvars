#Provider non-pci_db_dev
target_account_key = "811307098632"
#Provider non-pci_eks_dev
eks_account_key = "768307853592"
eks_account_key1 = "638284079619"
primary_region = "us-east-1"
other_region = "us-west-1"


eks_role_us-east-1 = "cross-account-offlineRes-int-role-us-east-1"
eks_role_us-west-1 = "cross-account-offlineRes-int-role-us-west-1"

eks_role1_us-east-1 = "cross-account-offlineRes-int-role-us-east-1"
eks_role1_us-west-1 = "cross-account-offlineRes-int-role-us-west-1"

dynamo_access_policy = [
  "dynamodb:BatchGetItem",
  "dynamodb:BatchWriteItem",
  "dynamodb:ConditionCheckItem",
  "dynamodb:PutItem",
  "dynamodb:DescribeTable",
  "dynamodb:DeleteItem",
  "dynamodb:GetItem",
  "dynamodb:Scan",
  "dynamodb:Query",
  "dynamodb:UpdateItem",
  "s3:GetObject",
  "s3:ListBucket",
  "s3:PutObject",
  "s3:DeleteObject"
]

dynamodb_table_name = "offlineRes-int"
s3_bucket_name = "offlineres-int"
