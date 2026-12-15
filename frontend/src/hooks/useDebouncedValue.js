import {useEffect,useState} from 'react';
export default function useDebouncedValue(value,delay=250) {
  const [current,setCurrent]=useState(value);
  useEffect(()=>{const timer=setTimeout(()=>setCurrent(value),delay);return()=>clearTimeout(timer);},[value,delay]);
  return current;
}
