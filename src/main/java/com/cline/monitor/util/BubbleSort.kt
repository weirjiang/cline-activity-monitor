package com.cline.monitor.util

/**
 * 冒泡排序算法
 * 时间复杂度: O(n²)
 * 空间复杂度: O(1)
 * 稳定排序: 是
 */
object BubbleSort {

    /**
     * 对 Int 数组进行冒泡排序（原地排序）
     * @param arr 要排序的数组
     * @return 排序后的数组（返回自身引用）
     */
    fun sort(arr: IntArray): IntArray {
        if (arr.size <= 1) return arr
        
        for (i in arr.indices) {
            var swapped = false
            // 每次冒泡后，最后 i 个元素已排好序
            for (j in 0 until arr.size - 1 - i) {
                if (arr[j] > arr[j + 1]) {
                    // 交换元素
                    val temp = arr[j]
                    arr[j] = arr[j + 1]
                    arr[j + 1] = temp
                    swapped = true
                }
            }
            // 如果没有交换，说明已经排序完成
            if (!swapped) break
        }
        return arr
    }

    /**
     * 对 List<Int> 进行冒泡排序
     * @param list 要排序的列表
     * @return 排序后的新列表
     */
    fun sort(list: List<Int>): List<Int> {
        if (list.size <= 1) return list.toList()
        
        val result = list.toIntArray()
        sort(result)
        return result.toList()
    }

    /**
     * 泛型版本的冒泡排序（支持任意可比较类型）
     * @param arr 要排序的数组
     * @param comparator 比较器
     */
    fun <T> sort(arr: Array<T>, comparator: (T, T) -> Int): Array<T> {
        if (arr.size <= 1) return arr
        
        for (i in arr.indices) {
            var swapped = false
            for (j in 0 until arr.size - 1 - i) {
                if (comparator(arr[j], arr[j + 1]) > 0) {
                    val temp = arr[j]
                    arr[j] = arr[j + 1]
                    arr[j + 1] = temp
                    swapped = true
                }
            }
            if (!swapped) break
        }
        return arr
    }

    /**
     * 降序排序
     */
    fun sortDescending(arr: IntArray): IntArray {
        if (arr.size <= 1) return arr
        
        for (i in arr.indices) {
            var swapped = false
            for (j in 0 until arr.size - 1 - i) {
                if (arr[j] < arr[j + 1]) {
                    val temp = arr[j]
                    arr[j] = arr[j + 1]
                    arr[j + 1] = temp
                    swapped = true
                }
            }
            if (!swapped) break
        }
        return arr
    }

    @JvmStatic
    fun main(args: Array<String>) {
        // 测试用例
        val array1 = intArrayOf(64, 34, 25, 12, 22, 11, 90)
        println("原始数组: ${array1.contentToString()}")
        
        sort(array1)
        println("排序后:   ${array1.contentToString()}")
        
        val array2 = intArrayOf(5, 2, 8, 1, 9)
        sortDescending(array2)
        println("降序排序: ${array2.contentToString()}")
        
        val list = listOf(3, 1, 4, 1, 5, 9, 2, 6)
        println("List排序: ${sort(list)}")
    }
}
