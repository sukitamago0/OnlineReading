from transformers import AutoTokenizer, AutoModelForSeq2SeqLM
from flask import Flask, request, jsonify
from flask_cors import CORS
import torch
import sentencepiece
import tiktoken

app = Flask(__name__)
CORS(app)

# 加载中文预训练模型
model_name = "IDEA-CCNL/Randeng-Pegasus-238M-Chinese"  # 使用原始模型
tokenizer = AutoTokenizer.from_pretrained(model_name)
model = AutoModelForSeq2SeqLM.from_pretrained(model_name)

@app.route('/summarize', methods=['POST'])
def summarize():
    try:
        # 直接获取输入文本
        text = request.json.get('text', '')
        
        if not text:
            return jsonify({
                "code": 400,
                "message": "输入文本不能为空"
            }), 400

        # 直接使用原始文本生成摘要
        inputs = tokenizer(text, return_tensors="pt", max_length=512, truncation=True)
        summary_ids = model.generate(
            inputs["input_ids"],
            max_length=100,
            min_length=30,
            num_beams=4,
            early_stopping=True
        )
        summary = tokenizer.decode(summary_ids[0], skip_special_tokens=True)

        return jsonify({
            "code": 200,
            "message": "success",
            "data": summary
        })
    except Exception as e:
        return jsonify({
            "code": 500,
            "message": f"处理过程中出现错误: {str(e)}"
        }), 500

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000)