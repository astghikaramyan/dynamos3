#Provider non-pci_db_nonprod
target_account_key = "731670199554"
#Provider non-pci_eks_nonprod
eks_account_key = "638284079619"
primary_region = "us-east-1"
other_region = "us-west-1"

eks_role_us-east-1 = "cross-account-offlineRes-role-us-east-1"
eks_role_us-west-1 = "cross-account-offlineRes-role-us-west-1"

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

dynamodb_table_name = "offlineRes"
s3_bucket_name = "offlineres-non-prod"
